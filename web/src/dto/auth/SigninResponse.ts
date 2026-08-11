import { z } from "zod";

export const SigninResponseSchema = z.object({
	token: z.string().nullable(),
	verified: z.boolean()
});

export type SigninResponse = z.infer<typeof SigninResponseSchema>;
