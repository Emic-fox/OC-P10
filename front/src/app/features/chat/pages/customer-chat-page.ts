import { Component, computed, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { of, switchMap } from 'rxjs';
import { ErrorMessage } from '../../../shared/components/error-message';
import { AuthService } from '../../auth/auth.service';
import { ChatApiService } from '../chat-api.service';
import { Conversation, Message } from '../chat.interfaces';
import { MessageForm } from '../components/message-form';
import { MessageList } from '../components/message-list';

@Component({
  imports: [ErrorMessage, MessageForm, MessageList],
  selector: 'app-customer-chat-page',
  template: `
    <h1 class="mb-4 text-2xl font-bold">Service client</h1>
    <p class="mb-2" role="status">{{ status() }}</p>
    <app-error-message class="mb-2" [message]="error()" />

    <app-message-list [messages]="messages()" [userId]="userId" />
    <app-message-form (submitted)="send($event)" />
  `,
})
export class CustomerChatPage {
  private readonly api = inject(ChatApiService);
  protected readonly userId = inject(AuthService).user()!.id;

  private readonly conversation = signal<Conversation | null>(null);
  protected readonly messages = signal<Message[]>([]);
  protected readonly error = signal('');

  protected readonly status = computed(() => {
    const conversation = this.conversation();
    switch (conversation?.status) {
      case 'IN_PROGRESS':
        return `Vous échangez avec ${conversation.advisorName}.`;
    }
    return conversation
      ? 'Votre demande est en attente, un conseiller va vous répondre.'
      : 'Écrivez votre message pour commencer.';
  });

  constructor() {
    this.api
      .getConversations()
      .pipe(
        switchMap(([conversation]) => {
          this.conversation.set(conversation ?? null);
          return conversation ? this.api.getMessages(conversation.id) : of([]);
        }),
        takeUntilDestroyed(),
      )
      .subscribe((history) => this.messages.set(history));
  }

  protected send(content: string) {
    this.error.set('');
    this.api.sendMessage({ content }).subscribe({
      error: () => this.error.set("Le message n'a pas pu être envoyé."),
    });
  }
}