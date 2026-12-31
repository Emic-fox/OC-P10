export type ConversationStatus = 'PENDING' | 'IN_PROGRESS' | 'CLOSURE_REQUESTED' | 'CLOSED';

export interface Conversation {
  id: string;
  status: ConversationStatus;
  customerName: string;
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
  content: string;
}