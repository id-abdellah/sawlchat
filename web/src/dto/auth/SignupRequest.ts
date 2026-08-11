import { z } from "zod";

export const SignupRequestSchema = z.object({
	firstName: z
		.string()
		.min(4, { error: "first name should be at least 4 characters long." })
		.max(20),
	lastName: z
		.string()
		.min(4, { error: "last name should be at least 4 characters long." })
		.max(20),
	email: z.email({ error: "please enter a valid email address." }),
	password: z
		.string()
		.min(8, { error: "password should be at leas 8 charachter long." }),
});

export type SignupRequest = z.infer<typeof SignupRequestSchema>;
