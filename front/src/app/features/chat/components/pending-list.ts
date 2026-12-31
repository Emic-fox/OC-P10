import { DatePipe } from '@angular/common';
import { Component, input } from '@angular/core';
import { Conversation } from '../chat.interfaces';

/** Conversations qu'aucun conseiller n'a encore prises en charge. */
@Component({
  imports: [DatePipe],
  selector: 'app-pending-list',
  template: `
    <ul class="mb-6 grid gap-3">
      @for (conversation of conversations(); track conversation.id) {
        <li class="grid gap-1">
          {{ conversation.customerName }}, {{ conversation.createdAt | date: 'dd/MM HH:mm' }}
        </li>
      }
    </ul>
  `,
})
export class PendingList {
  readonly conversations = input.required<Conversation[]>();
}