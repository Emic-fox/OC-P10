import { DatePipe } from '@angular/common';
import { Component, input, output } from '@angular/core';
import { Conversation } from '../chat.interfaces';
import { Button } from '../../../shared/components/button';

/** Conversations qu'aucun conseiller n'a encore prises en charge. */
@Component({
  imports: [Button, DatePipe],
  selector: 'app-pending-list',
  template: `
    <ul class="mb-6 grid gap-3">
      @for (conversation of conversations(); track conversation.id) {
        <li class="flex flex-wrap items-center gap-2">
          {{ conversation.customerName }}, {{ conversation.createdAt | date: 'dd/MM HH:mm' }}
          <app-button (click)="assigned.emit(conversation)">
            Prendre en charge<span class="sr-only"> {{ conversation.customerName }}</span>
          </app-button>
        </li>
      }
    </ul>
  `,
})
export class PendingList {
  readonly conversations = input.required<Conversation[]>();
  readonly assigned = output<Conversation>();
}
