import { Component, computed, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { AuthService } from '../../auth/auth.service';
import { ChatApiService } from '../chat-api.service';
import { ChatSocketService } from '../chat-socket.service';
import { Conversation, mergeMessages, Message, ServerEvent } from '../chat.interfaces';
import { PendingList } from '../components/pending-list';
import { ErrorMessage } from '../../../shared/components/error-message'
import { ConversationList } from '../components/conversation-list';
import { MessageForm } from '../components/message-form';
import { MessageList } from '../components/message-list';

@Component({
  imports: [ConversationList, ErrorMessage, MessageForm, MessageList, PendingList],
  providers: [ChatSocketService],
  selector: 'app-advisor-chat-page',
  template: `
    <h1 class="mb-4 text-2xl font-bold">Espace conseiller</h1>
    <p class="mb-2" role="status">
      {{ mine().length }} conversation(s) en cours et {{ pending().length }} conversation(s) en attente
    </p>

    <div class="grid gap-8 md:grid-cols-2">
      <div>
        <h2 class="mb-2 text-xl font-bold">Mes conversations</h2>
        <app-conversation-list
          [conversations]="mine()"
          [selectedId]="selectedId()"
          [unread]="unread()"
          (opened)="open($event)"
        />

        <h2 class="mb-2 text-xl font-bold">En attente</h2>
        <app-pending-list [conversations]="pending()" (assigned)="assign($event)" />
      </div>

      @if (selected(); as conversation) {
        <section aria-labelledby="thread-title">
          <h2 id="thread-title" class="mb-2 text-xl font-bold">{{ conversation.customerName }}</h2>
          <app-message-list [messages]="messages()" [userId]="userId" />
          <app-message-form [disabled]="socket.closed()" (submitted)="send(conversation, $event)" />
        </section>
      }
    </div>

    <app-error-message class="mb-2" [message]="error()" />
  `,
})
export class AdvisorChatPage {
  private readonly api = inject(ChatApiService);
  protected readonly socket = inject(ChatSocketService);
  protected readonly userId = inject(AuthService).user()!.id;

  private readonly conversations = signal<Conversation[]>([]);
  protected readonly pending = computed(() =>
    this.conversations().filter((c) => c.status === 'PENDING'),
  );
  protected readonly mine = computed(() =>
    this.conversations().filter((c) => c.status === 'IN_PROGRESS' && c.advisorId === this.userId),
  );
  protected readonly selectedId = signal<string | null>(null);
  /** Relue dans la liste, pour suivre les changements d'état de la conversation ouverte. */
  protected readonly selected = computed(
    () => this.conversations().find((c) => c.id === this.selectedId()) ?? null,
  );
  protected readonly messages = signal<Message[]>([]);
  protected readonly unread = signal<ReadonlySet<string>>(new Set());
  private readonly actionError = signal('');
  protected readonly error = computed(() =>
    this.socket.closed() ? 'Connexion perdue. Rechargez la page.' : this.actionError(),
  );

  constructor() {
    this.api
      .getConversations()
      .pipe(takeUntilDestroyed())
      .subscribe((conversations) => this.conversations.set(conversations));

    this.socket.events$.pipe(takeUntilDestroyed()).subscribe((event) => this.onEvent(event));
  }

  protected assign(conversation: Conversation) {
    this.actionError.set('');
    this.api.assign(conversation.id).subscribe({
      next: (assigned) => {
        this.replaceConversation(assigned);
        this.open(assigned);
      },
      error: () => this.actionError.set("Cette conversation n'est plus en attente."),
    });
  }

  private onEvent(event: ServerEvent) {
  switch (event.type) {
    case 'MESSAGE':
      if (event.payload.conversationId === this.selected()?.id) {
        this.messages.update((current) => mergeMessages(current, [event.payload]));
      } else {
        this.unread.update((ids) => new Set([...ids, event.payload.conversationId]));
      }
      break;
    case 'CONVERSATION':
      this.replaceConversation(event.payload);
      break;
  }
}

  /** Ajoute la conversation, ou remplace son ancienne version. */
  private replaceConversation(conversation: Conversation) {
    this.conversations.update((list) => [
      ...list.filter((c) => c.id !== conversation.id),
      conversation,
    ]);
  }

  protected open(conversation: Conversation) {
    this.selectedId.set(conversation.id);
    this.messages.set([]);
    this.unread.update((ids) => new Set([...ids].filter((id) => id !== conversation.id)));
    this.loadMessages(conversation);
  }

  protected send(conversation: Conversation, content: string) {
    this.actionError.set('');
    this.api.sendMessage({ conversationId: conversation.id, content }).subscribe({
      error: () => this.actionError.set("Le message n'a pas pu être envoyé."),
    });
  }

  private loadMessages(conversation: Conversation) {
    this.api.getMessages(conversation.id).subscribe((history) => {
      // Le conseiller a pu ouvrir une autre conversation entre-temps
      if (this.selected()?.id === conversation.id) {
        this.messages.update((current) => mergeMessages(current, history));
      }
    });
  }
}