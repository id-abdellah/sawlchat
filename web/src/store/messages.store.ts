import type { WsChatMessageResponse } from "@/dto/WsChatMessageDTOs";
import { create } from "zustand";
import { immer } from "zustand/middleware/immer";

export type MessagesStore = {
	messagesByConversationId: Record<number, WsChatMessageResponse[]>,
	unreadCountsByConversationId: Record<number, number>
}


export const useMessagesStore = create<MessagesStore>()(
	immer(() => ({
		messagesByConversationId: {},
		unreadCountsByConversationId: {}
	})
	)
);

export function loadMessages(conversationId: number, messages: WsChatMessageResponse[]) {
	useMessagesStore.setState(s => {
		s.messagesByConversationId[conversationId] = messages
	})
}

export function addMessage(msg: WsChatMessageResponse) {
	useMessagesStore.setState(s => {
		if (!(msg.conversationId in s.messagesByConversationId)) {
			s.messagesByConversationId[msg.conversationId] = []
		}
		s.messagesByConversationId[msg.conversationId].push(msg)
	})
}

export function incrementUnreadCount(conversationId: number) {
	useMessagesStore.setState(s => {
		if (!(conversationId in s.unreadCountsByConversationId)) s.unreadCountsByConversationId[conversationId] = 0;
		s.unreadCountsByConversationId[conversationId] += 1;
	})
}

export function resetUnreadCount(conversationId: number) {
	useMessagesStore.setState(s => {
		if (!(conversationId in s.unreadCountsByConversationId)) return
		s.unreadCountsByConversationId[conversationId] = 0;
	})

}