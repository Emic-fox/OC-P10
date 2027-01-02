import { HttpClient } from '@angular/common/http';
import { inject, Service } from '@angular/core';
import { Conversation, Message } from './chat.interfaces';

/** Appels REST : lire l'existant et changer l'état d'une conversation. */
@Service()
export class ChatApiService {
  private readonly http = inject(HttpClient);

  getConversations() {
    return this.http.get<Conversation[]>('/api/conversations');
  }

  getMessages(conversationId: string) {
    return this.http.get<Message[]>(`/api/conversations/${conversationId}/messages`);
  }

  assign(conversationId: string) {
    return this.http.post<Conversation>(`/api/conversations/${conversationId}/assignment`, null);
  }

  requestClosure(conversationId: string) {
    return this.http.post<Conversation>(
      `/api/conversations/${conversationId}/closure-request`,
      null,
    );
  }

  declineClosure(conversationId: string) {
    return this.http.delete<Conversation>(`/api/conversations/${conversationId}/closure-request`);
  }

  confirmClosure(conversationId: string) {
    return this.http.post<Conversation>(`/api/conversations/${conversationId}/closure`, null);
  }
}
