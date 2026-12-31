import { Component, computed, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { ChatApiService } from '../chat-api.service';
import { Conversation } from '../chat.interfaces';
import { PendingList } from '../components/pending-list';

@Component({
  imports: [PendingList],
  selector: 'app-advisor-chat-page',
  template: `
    <h1 class="mb-4 text-2xl font-bold">Espace conseiller</h1>
    <p class="mb-2">{{ pending().length }} conversation(s) en attente</p>

    <h2 class="mb-2 text-xl font-bold">En attente</h2>
    <app-pending-list [conversations]="pending()" />
  `,
})
export class AdvisorChatPage {
  private readonly api = inject(ChatApiService);

  private readonly conversations = signal<Conversation[]>([]);
  protected readonly pending = computed(() =>
    this.conversations().filter((c) => c.status === 'PENDING'),
  );

  constructor() {
    this.api
      .getConversations()
      .pipe(takeUntilDestroyed())
      .subscribe((conversations) => this.conversations.set(conversations));
  }
}