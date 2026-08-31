import z from "zod"
import { userSearchResponseSchema } from "./UserSearchResponse"

export type AddPrivateConversationRequest = {
	with: String
}

export const conversationMemberSchema = userSearchResponseSchema.omit({ id: true }).extend({
	userId: z.number(),
	role: z.enum(["OWNER", "ADMIN", "MEMBER"])
});

export const conversationSchema = z.object({
	id: z.number(),
	name: z.string().nonempty(),
	description: z.string().nullable(),
	profileUrl: z.string(),
	type: z.enum(["PRIVATE", "GROUP"]),
	createdAt: z.iso.datetime(),
	lastUpdatedAt: z.iso.datetime(),
	members: z.array(conversationMemberSchema)
});

export type ConversationMember = z.infer<typeof conversationMemberSchema>;
export type Conversation = z.infer<typeof conversationSchema>;