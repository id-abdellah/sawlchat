import { RefreshCwIcon } from "lucide-react";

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

export default function VerifyEmailPage() {
	return (
		<div className="h-dvh flex justify-center items-center">
			<Card className="mx-auto max-w-sm">
				<CardHeader>
					<CardTitle>Verify your login</CardTitle>
					<CardDescription>
						Enter the OTP we sent to your email address:{" "}
						<span className="font-medium">m@example.com</span>.
					</CardDescription>
				</CardHeader>
				<CardContent>
					<Field>
						<div className="flex items-center justify-between">
							<FieldLabel htmlFor="otp-verification">
								Verification code
							</FieldLabel>
							<Button variant="outline" size="xs">
								<RefreshCwIcon />
								Resend Code
							</Button>
						</div>
						<InputOTP maxLength={6} id="otp-verification" required>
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
							<span className="text-xs">
								Please consider to check spam folder.
							</span>
						</FieldDescription>
					</Field>
				</CardContent>
				<CardFooter>
					<Field>
						<Button
							type="submit"
							className="w-full bg-primary text-primary-foreground"
						>
							Verify
						</Button>
					</Field>
				</CardFooter>
			</Card>
		</div>
	);
}
