import { Component, inject, signal } from '@angular/core';
import { ErrorMessage } from '../../../shared/components/error-message';
import { ChatApiService } from '../chat-api.service';
import { MessageForm } from '../components/message-form';

@Component({
  imports: [ErrorMessage, MessageForm],
  selector: 'app-customer-chat-page',
  template: `
    <h1 class="mb-4 text-2xl font-bold">Service client</h1>
    <p class="mb-2">Écrivez votre message, un conseiller vous répondra.</p>
    <app-error-message class="mb-2" [message]="error()" />

    <app-message-form (submitted)="send($event)" />
  `,
})
export class CustomerChatPage {
  private readonly api = inject(ChatApiService);

  protected readonly error = signal('');

  protected send(content: string) {
    this.error.set('');
    this.api.sendMessage({ content }).subscribe({
      error: () => this.error.set("Le message n'a pas pu être envoyé."),
    });
  }
}