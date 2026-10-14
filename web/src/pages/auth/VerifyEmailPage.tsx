import { Loader, RefreshCwIcon } from "lucide-react";

import { Button } from "@/shared/components/ui/button";
import {
	Card,
	CardContent,
	CardDescription,
	CardFooter,
	CardHeader,
	CardTitle,
} from "@/shared/components/ui/card";
import {
	Field,
	FieldDescription,
	FieldLabel,
} from "@/shared/components/ui/field";
import {
	InputOTP,
	InputOTPGroup,
	InputOTPSeparator,
	InputOTPSlot,
} from "@/shared/components/ui/input-otp";
import { REGEXP_ONLY_DIGITS } from "input-otp";
import { useState } from "react";
import { useMutation } from "@tanstack/react-query";
import { Api } from "@/api/api";
import type { ApiResponse } from "@/dto/ApiResponse";
import type { VerifyOtpRequest } from "@/api/generated";

export default function VerifyEmailPage() {

	const [otpValue, setOtpValue] = useState<string>("");
	const [isInvalid, setIsInvalid] = useState<boolean>(false);

	const verifyOtp = useMutation({
		mutationFn: async () => Api.post<ApiResponse<void>, VerifyOtpRequest>("/api/v1/otp/verify", { otp: otpValue }),
		onSuccess: () => {
			location.href = "/"
		},
		onError: () => {
			setIsInvalid(true)
		},
		onMutate: () => {
			setIsInvalid(false)
		}
	})

	const resendOtp = useMutation({
		mutationFn: async () => Api.post<ApiResponse<void>, any>("/api/v1/otp/create", null)
	})

	return (
		<div className="h-dvh flex justify-center items-center">
			<Card className="mx-auto max-w-sm">
				<CardHeader>
					<CardTitle>Verify your login</CardTitle>
					<CardDescription>
						Enter the OTP we sent to your email address.
					</CardDescription>
				</CardHeader>
				<CardContent>
					<Field>
						<div className="flex items-center justify-between">
							<FieldLabel htmlFor="otp-verification">
								Verification code
							</FieldLabel>
							<Button disabled={resendOtp.isSuccess || resendOtp.isPending} variant="outline" size="xs" onClick={() => resendOtp.mutate()}>
								<RefreshCwIcon className={resendOtp.isPending ? "animate-spin" : "animate-none"} />
								{
									resendOtp.isSuccess
										? "OTP sent"
										: "Resend OTP"
								}
							</Button>
						</div>
						<InputOTP value={otpValue} onChange={(v) => setOtpValue(v)} minLength={6} maxLength={6} id="otp-verification" pattern={REGEXP_ONLY_DIGITS} required>
							<InputOTPGroup className="*:data-[slot=input-otp-slot]:h-12 *:data-[slot=input-otp-slot]:w-11 *:data-[slot=input-otp-slot]:text-xl">
								<InputOTPSlot index={0} />
								<InputOTPSlot index={1} />
								<InputOTPSlot index={2} />
							</InputOTPGroup>
							<InputOTPSeparator className="mx-2" />
							<InputOTPGroup className="*:data-[slot=input-otp-slot]:h-12 *:data-[slot=input-otp-slot]:w-11 *:data-[slot=input-otp-slot]:text-xl">
								<InputOTPSlot index={3} />
								<InputOTPSlot index={4} />
								<InputOTPSlot index={5} />
							</InputOTPGroup>
						</InputOTP>
						<FieldDescription>
							{isInvalid && <span className="text-xs text-destructive">invalid OTP <br /></span>}
							<span className="text-xs">
								Please consider to check spam folder.
							</span>
						</FieldDescription>
					</Field>
				</CardContent>
				<CardFooter>
					<Field>
						<Button
							onClick={() => verifyOtp.mutate()}
							disabled={verifyOtp.isPending}
							type="submit"
							className="w-full bg-primary text-primary-foreground"
						>
							{verifyOtp.isPending && <Loader className="mr-1 animate-spin" />}
							Verify
						</Button>
					</Field>
				</CardFooter>
			</Card>
		</div>
	);
}
