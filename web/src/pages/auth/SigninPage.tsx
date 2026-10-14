import { Button } from "@/shared/components/ui/button";
import {
	Card,
	CardContent,
	CardDescription,
	CardFooter,
	CardHeader,
	CardTitle,
} from "@/shared/components/ui/card";
import { Input } from "@/shared/components/ui/input";
import { Label } from "@/shared/components/ui/label";
import { Link, useLocation, useNavigate } from "react-router";
import z from "zod";
import { useForm, type SubmitHandler } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import { Api } from "@/api/api";
import type { ApiResponse } from "@/dto/ApiResponse";
import { authStoreLogin } from "@/store/auth.store";
import { Loader } from "lucide-react";
import type { SigninRequest, SigninResponse } from "@/api/generated";

const SigninRequestSchema = z.object({
	email: z.email({ error: "please enter a valid email address" }),
	password: z.string().nonempty({ error: "password field is required" }).min(8, { error: "password should be at leas 8 charachter long." }),
});

type FormData = z.infer<typeof SigninRequestSchema>;

export default function SigninPage() {
	const navigate = useNavigate();
	const location = useLocation();
	const {
		register,
		handleSubmit,
		formState: { errors, isSubmitting },
		setError,
	} = useForm<FormData>({
		resolver: zodResolver(SigninRequestSchema),
		defaultValues: {
			email: location.state?.email ?? "",
		},
	});

	const onSubmit: SubmitHandler<FormData> = async (data: FormData) => {
		try {
			const res = await Api.post<ApiResponse<SigninResponse>, SigninRequest>("/api/v1/auth/signin", data);
			authStoreLogin(res.data.token!);
			navigate("/", { replace: true });
		} catch (error) {
			if (error instanceof Error) {
				setError("root", { message: error.message });
			}
		}
	};

	return (
		<div className="h-dvh flex justify-center items-center p-6">
			<Card className="w-full max-w-sm">
				<CardHeader>
					<CardTitle className="text-4xl pb-4 text-primary font-black">
						Sawl Chat
					</CardTitle>
					<CardDescription>
						Enter your email and password below to login to your account
					</CardDescription>
				</CardHeader>
				<CardContent>
					<form onSubmit={handleSubmit(onSubmit)} id="signin-form">
						<div className="flex flex-col gap-6">
							<div className="grid gap-2">
								<Label htmlFor="email">Email</Label>
								<Input
									id="email"
									type="email"
									placeholder="m@example.com"
									{...register("email")}
								/>
								{errors.email && (
									<p className="text-xs text-destructive">
										{errors.email.message}
									</p>
								)}
							</div>
							<div className="grid gap-2">
								<div className="flex items-center">
									<Label htmlFor="password">Password</Label>
									{/* <a
										
										href="#"
										className="ml-auto inline-block text-sm underline-offset-4 hover:underline"
									>
										Forgot your password?
									</a> */}
								</div>
								<Input
									id="password"
									type="password"
									{...register("password")}
								/>
								{errors.password && (
									<p className="text-xs text-destructive">
										{errors.password.message}
									</p>
								)}
							</div>
						</div>
					</form>
					<div className="mt-2 text-xs text-muted-foreground">
						Don't have account?
						<Link
							to={"/signup"}
							className="text-blue-600 hover:underline cursor-pointer"
						>
							Sign up
						</Link>
					</div>
					{errors.root && (
						<p className="mt-1 text-xs text-destructive">
							{errors.root.message}
						</p>
					)}
				</CardContent>
				<CardFooter className="flex-col gap-2">
					<Button
						disabled={isSubmitting}
						form="signin-form"
						type="submit"
						className="w-full cursor-pointer active:scale-95"
					>
						{isSubmitting && <Loader className="mr-1" />}
						Login
					</Button>
				</CardFooter>
			</Card>
		</div>
	);
}
