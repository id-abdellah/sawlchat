import z from "zod";


export const userSearchResponseSchema = z.object({
	id: z.number(),
	firstName: z.string().nonempty(),
	lastName: z.string().nonempty(),
	email: z.email().nonempty(),
	profileUrl: z.string().nonempty(),
})

export type UserSearchResponse = z.infer<typeof userSearchResponseSchema>