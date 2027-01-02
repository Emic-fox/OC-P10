import { Service, signal } from '@angular/core';
import { Observable } from 'rxjs';
import { webSocket } from 'rxjs/webSocket';
import { SendMessageRequest, ServerEvent } from './chat.interfaces';

@Service({ autoProvided: false })
export class ChatSocketService {
  readonly closed = signal(false);

  private readonly socket = webSocket<ServerEvent | SendMessageRequest>({
    url: '/ws/chat',
    closeObserver: { next: () => this.closed.set(true) },
  });

  readonly events$ = this.socket.asObservable() as Observable<ServerEvent>;

  send(request: SendMessageRequest) {
    this.socket.next(request);
  }
}
