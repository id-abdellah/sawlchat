import { z } from "zod";

export const SigninRequestSchema = z.object({
	email: z.email({ error: "please enter a valid email address" }),
	password: z.string().nonempty({ error: "password field is required" }).min(8, { error: "password should be at leas 8 charachter long." }),
});

export type SigninRequest = z.infer<typeof SigninRequestSchema>;
