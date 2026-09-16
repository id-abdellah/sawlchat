import z from "zod"
import { userSearchResponseSchema } from "./UserSearchResponse"


export type AddUsersToGroupConversationRequest = {
	idList: number[],
	conversationId: number
}

export const conversationMemberSchema = userSearchResponseSchema.extend({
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


export type CreateConversationRequest = {
	type: Conversation["type"],
	usersId: number[],
	name: string | null,
	description: string | null
}
