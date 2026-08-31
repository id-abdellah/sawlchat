import z from "zod";

export const meResponseSchema = z.object({
	id: z.number(),
	firstName: z.string().nonempty(),
	lastName: z.string().nonempty(),
	role: z.enum(["ROLE_USER", "ROLE_ADMIN"]),
	email: z.email().nonempty(),
	profileUrl: z.string().nonempty(),
	isEmailVerified: z.boolean()
})

export type MeResponse = z.infer<typeof meResponseSchema>