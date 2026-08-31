import { z } from "zod";

export const SigninResponseSchema = z.object({
	token: z.string()
});

export type SigninResponse = z.infer<typeof SigninResponseSchema>;
