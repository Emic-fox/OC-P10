import { Service, signal } from '@angular/core';
import { webSocket } from 'rxjs/webSocket';
import { ServerEvent } from './chat.interfaces';

@Service({ autoProvided: false })
export class ChatSocketService {
  readonly closed = signal(false);

  private readonly socket = webSocket<ServerEvent>({
    url: '/ws/chat',
    closeObserver: { next: () => this.closed.set(true) },
  });

  readonly events$ = this.socket.asObservable();
}