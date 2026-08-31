import { z } from "zod";

export const verifyEmailRequestSchema = z.object({
	otp: z.string().min(6).max(6)
})

export const verifyEmailResponseSchema = z.object({
	isVerified: z.boolean()
})

export type VerifyEmailRequest = z.infer<typeof verifyEmailRequestSchema>;
export type VerifyEmailResponse = z.infer<typeof verifyEmailResponseSchema>;