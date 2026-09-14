import z from "zod";
import { userSearchResponseSchema } from "./UserSearchResponse";


export const wsChatMessageAttachementSchema = z.object({
	id: z.number(),
	url: z.string().nonempty(),
	type: z.enum(["AUDIO", "IMAGE", "VIDEO", "FILE"])
})

export const wsChatMessageSchema = z.object({
	sender: userSearchResponseSchema,
	receiver: userSearchResponseSchema.nullable(),
	conversationId: z.number(),
	content: z.string().nullable(),
	type: z.enum(["TEXT", "AUDIO", "SYSTEM"]),
	attachments: z.array(wsChatMessageAttachementSchema).nullable()
});


export const wsChatMessageResponseSchema = wsChatMessageSchema.extend({
	id: z.number(),
	isEdited: z.boolean(),
	createdAt: z.iso.datetime(),
	lastUpdatedAt: z.iso.datetime()
})

export type WsMessageWrapperTypes = "MESSAGE" | "NOTIFICATION_CONVERSATION_ADDED" | "NOTIFICATION_MESSAGE_ARRIVED"

export type WsMessageWrapper<T> = {
	type: WsMessageWrapperTypes,
	payload: T
}

export type WsChatMessageAttachement = z.infer<typeof wsChatMessageAttachementSchema>
export type WsChatMessageRequest = z.infer<typeof wsChatMessageSchema>;
export type WsChatMessageResponse = z.infer<typeof wsChatMessageResponseSchema>