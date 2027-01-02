import { Component, input, output } from '@angular/core';
import { Conversation } from '../chat.interfaces';

/** Conversations du conseiller, pour passer de l'une à l'autre. */
@Component({
  selector: 'app-conversation-list',
  template: `
    <ul class="mb-6 grid gap-3">
      @for (conversation of conversations(); track conversation.id) {
        <li class="grid">
          <button
            type="button"
            class="rounded border border-primary px-4 py-2 text-primary aria-pressed:bg-primary aria-pressed:text-white"
            [attr.aria-pressed]="conversation.id === selectedId()"
            (click)="opened.emit(conversation)"
          >
            {{ conversation.customerName }}
          </button>
          @if (unread().has(conversation.id)) {
            (nouveau message)
          }
        </li>
      }
    </ul>
  `,
})
export class ConversationList {
  readonly conversations = input.required<Conversation[]>();
  readonly selectedId = input.required<string | null>();
  readonly unread = input.required<ReadonlySet<string>>();
  readonly opened = output<Conversation>();
}
