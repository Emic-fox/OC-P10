import { DatePipe } from '@angular/common';
import { afterRenderEffect, Component, ElementRef, input, viewChild } from '@angular/core';
import { Message } from '../chat.interfaces';

@Component({
  imports: [DatePipe],
  selector: 'app-message-list',
  template: `
    <div
      #log
      class="mb-4 h-88 overflow-y-auto"
      role="log"
      aria-label="Messages"
      tabindex="0"
    >
      @for (message of messages(); track message.id) {
        <div class="mb-3 w-fit max-w-4/5" [class.ml-auto]="message.authorId === userId()">
          <span class="text-sm"
            >{{ message.authorName }}, {{ message.sentAt | date: 'HH:mm' }}</span
          >
          <p
            class="rounded-lg px-3 py-2 wrap-anywhere whitespace-pre-line"
            [class]="message.authorId === userId() ? 'bg-blue-100' : 'bg-gray-100'"
          >
            {{ message.content }}
          </p>
        </div>
      } @empty {
        <p>Aucun message pour le moment.</p>
      }
    </div>
  `,
})
export class MessageList {
  readonly messages = input.required<Message[]>();
  /** Pour distinguer ses propres messages. */
  readonly userId = input.required<string>();

  private readonly log = viewChild.required<ElementRef<HTMLElement>>('log');

  constructor() {
    // Positionne sur le dernier message au chargement de la page
    afterRenderEffect(() => {
      this.messages();
      const element = this.log().nativeElement;
      element.scrollTop = element.scrollHeight;
    });
  }
}