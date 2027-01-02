import { Component, computed, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { Observable, of, switchMap } from 'rxjs';
import { ErrorMessage } from '../../../shared/components/error-message';
import { AuthService } from '../../auth/auth.service';
import { ChatApiService } from '../chat-api.service';
import { ChatSocketService } from '../chat-socket.service';
import { Conversation, mergeMessages, Message, ServerEvent } from '../chat.interfaces';
import { ClosurePrompt } from '../components/closure-prompt';
import { MessageForm } from '../components/message-form';
import { MessageList } from '../components/message-list';

@Component({
  imports: [ClosurePrompt, ErrorMessage, MessageForm, MessageList],
  providers: [ChatSocketService],
  selector: 'app-customer-chat-page',
  template: `
    <h1 class="mb-4 text-2xl font-bold">Service client</h1>

    <app-message-list [messages]="messages()" [userId]="userId" />
    <app-message-form [disabled]="socket.closed()" (submitted)="send($event)" />

    <section class="mt-2">
      <p class="mb-1 text-slate-500" role="status">{{ status() }}</p>
      @if (closureRequest(); as request) {
        <app-closure-prompt
          (confirmed)="confirmClosure(request)"
          (declined)="declineClosure(request)"
        />
      }
    </section>
    
    <app-error-message class="mb-2" [message]="error()" />
  `,
})
export class CustomerChatPage {
  private readonly api = inject(ChatApiService);
  protected readonly socket = inject(ChatSocketService);
  protected readonly userId = inject(AuthService).user()!.id;

  private readonly conversation = signal<Conversation | null>(null);
  protected readonly messages = signal<Message[]>([]);
  private readonly actionError = signal('');
  protected readonly error = computed(() =>
    this.socket.closed() ? 'Connexion perdue. Rechargez la page.' : this.actionError(),
  );
  private readonly advisorAvailable = signal(true);

  protected readonly status = computed(() => {
    const conversation = this.conversation();
    switch (conversation?.status) {
      case 'IN_PROGRESS':
        return `Vous échangez avec ${conversation.advisorName}.`;
      case 'CLOSURE_REQUESTED':
        return `${conversation.advisorName} vous propose de terminer la conversation. Votre demande est-elle résolue ?`;
      case 'CLOSED':
        return 'Cette conversation est terminée. Écrivez un message pour en commencer une nouvelle.';
    }
    if (!this.advisorAvailable()) {
      return "Aucun conseiller n'est disponible. Laissez un message, un conseiller vous répondra plus tard.";
    }
    return conversation
      ? 'Votre demande est en attente, un conseiller va vous répondre.'
      : 'Un conseiller est disponible. Écrivez votre message pour commencer.';
  });

  protected readonly closureRequest = computed(() => {
    const conversation = this.conversation();
    return conversation?.status === 'CLOSURE_REQUESTED' ? conversation : null;
  });

  constructor() {
    // Chargement de l'historique de la conversation
    this.api
      .getConversations()
      .pipe(
        switchMap(([conversation]) => {
          this.conversation.set(conversation ?? null);
          return conversation ? this.api.getMessages(conversation.id) : of([]);
        }),
        takeUntilDestroyed(),
      )
      // mergeMessages pour ne pas écraser les éventuels messages reçus par websocket entre temps
      .subscribe((history) => this.messages.update((current) => mergeMessages(current, history)));

    // Abonnement au websocket pour recevoir les nouveaux messages
    this.socket.events$.pipe(takeUntilDestroyed()).subscribe((event) => this.onEvent(event));
  }

  protected send(content: string) {
    this.actionError.set('');
    this.socket.send({ content });
  }

  protected confirmClosure(conversation: Conversation) {
    this.answerClosure(this.api.confirmClosure(conversation.id));
  }

  protected declineClosure(conversation: Conversation) {
    this.answerClosure(this.api.declineClosure(conversation.id));
  }

  private answerClosure(answer$: Observable<Conversation>) {
    this.actionError.set('');
    answer$.subscribe({
      next: (conversation) => this.conversation.set(conversation),
      error: () => this.actionError.set('Réponse non enregistrée. Rechargez la page.'),
    });
  }

  private onEvent(event: ServerEvent) {
    switch (event.type) {
      case 'MESSAGE':
        this.messages.update((current) => mergeMessages(current, [event.payload]));
        break;
      case 'CONVERSATION':
        // Nouvelle conversation après une fermeture : on repart d'un fil vide
        if (event.payload.id !== this.conversation()?.id) this.messages.set([]);
        this.conversation.set(event.payload);
        break;
      case 'ERROR':
        this.actionError.set(event.payload);
        break;
      case 'AVAILABILITY':
        this.advisorAvailable.set(event.payload);
        break;
    }
  }
}