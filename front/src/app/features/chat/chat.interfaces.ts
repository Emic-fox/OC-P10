export type ConversationStatus = 'PENDING' | 'IN_PROGRESS' | 'CLOSURE_REQUESTED' | 'CLOSED';

export interface Conversation {
  id: string;
  status: ConversationStatus;
  customerName: string;
  advisorId: string | null;
  advisorName: string | null;
  createdAt: string;
}

export interface Message {
  id: string;
  conversationId: string;
  authorId: string;
  authorName: string;
  content: string;
  sentAt: string;
}

/** Ce que le navigateur envoie. */
export interface SendMessageRequest {
  /** Précisé seulement par le conseiller : un client n'a qu'une conversation ouverte. */
  conversationId?: string;
  content: string;
}

/** Ce que le serveur envoie : le type indique la forme du contenu. */
export type ServerEvent =
  | { type: 'MESSAGE'; payload: Message }
  | { type: 'CONVERSATION'; payload: Conversation }
  | { type: 'AVAILABILITY'; payload: boolean }
  | { type: 'ERROR'; payload: string };

/**
 * Réunit deux listes de messages, sans doublon et dans l'ordre d'envoi.
 * Un message peut arriver par le WebSocket pendant que l'historique se charge.
 */
export function mergeMessages(current: Message[], added: Message[]): Message[] {
  const byId = new Map([...current, ...added].map((message) => [message.id, message]));
  return [...byId.values()].sort((a, b) => Date.parse(a.sentAt) - Date.parse(b.sentAt));
}
