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