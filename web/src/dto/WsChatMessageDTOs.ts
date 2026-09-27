import type { UserSummaryResponse } from "@/api/generated";

export type WsEventType = "MESSAGE" | "NOTIFICATION_CONVERSATION_ADDED" | "NOTIFICATION_MESSAGE_ARRIVED"

export type WsEvent<T> = {
	type: WsEventType,
	payload: T
}

export type MessageAttachmentResponse = {
	id: number,
	url: string,
	type: "AUDIO" | "IMAGE" | "VIDEO" | "FILE"
}

export type MessageReactionResponse = {
	id: number,
	reactionType: "LIKE" | "LOVE" | "LAUGH" | "SAD" | "ANGRY" | "THUMBS_UP",
	user: UserSummaryResponse
}

export type MessageRequest = {
	conversationId: number,
	content: string,
	type: "TEXT" | "AUDIO" | "SYSTEM"
};

export type MessageResponse = {
	id: number,
	conversationId: number,
	content: string,
	type: "TEXT" | "AUDIO" | "SYSTEM",
	createdAt: string,
	lastUpdatedAt: string,
	sender: UserSummaryResponse,
	messageAttachments: MessageAttachmentResponse[],
	messageReactions: MessageReactionResponse[]

}