import { HttpClient } from '@angular/common/http';
import { inject, Service } from '@angular/core';
import { SendMessageRequest } from './chat.interfaces';

/** Appels REST : lire l'existant et changer l'état d'une conversation. */
@Service()
export class ChatApiService {
  private readonly http = inject(HttpClient);

  sendMessage(request: SendMessageRequest) {
    return this.http.post<void>('/api/conversations/messages', request);
  }
}