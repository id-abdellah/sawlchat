import type { ApiResponse } from "@/dto/ApiResponse";
import { Api } from "@/api/api";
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
import { zodResolver } from "@hookform/resolvers/zod";
import { Loader } from "lucide-react";
import { useForm, type SubmitHandler } from "react-hook-form";
import { Link, useNavigate } from "react-router";
import z from "zod";
import type { SignupRequest } from "@/api/generated";


const SignupRequestSchema = z.object({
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

type FormData = z.infer<typeof SignupRequestSchema>;

export default function SignupPage() {
	const navigate = useNavigate();

	const {
		register,
		handleSubmit,
		formState: { errors, isSubmitting },
		setError,
	} = useForm<FormData>({
		resolver: zodResolver(SignupRequestSchema),
	});

	const onSubmit: SubmitHandler<FormData> = async (data: FormData) => {
		try {
			await Api.post<ApiResponse<void>, SignupRequest>(
				"/api/v1/auth/signup",
				data,
			);

			navigate("/signin", {
				replace: true,
				state: {
					email: data.email,
				},
			});
		} catch (error) {
			if (error instanceof Error) {
				setError("root", { message: error.message });
			}
		}
	};

	return (
		<div className="h-dvh flex justify-center items-center p-6 min-h-screen">
			<Card className="w-full max-w-sm">
				<CardHeader>
					<CardTitle className="text-4xl pb-4 text-primary font-black">
						Sawl Chat
					</CardTitle>
					<CardDescription>
						Enter your informations below to sign up
					</CardDescription>
				</CardHeader>
				<CardContent>
					<form id="signup-form" onSubmit={handleSubmit(onSubmit)}>
						<div className="flex flex-col gap-4">
							<div className="grid gap-2">
								<Label htmlFor="firstName">First Name</Label>
								<Input id="firstName" type="text" {...register("firstName")} />
								{errors.firstName && (
									<p className="text-xs text-destructive">
										{errors.firstName.message}
									</p>
								)}
							</div>
							<div className="grid gap-2">
								<Label htmlFor="lastName">Last Name</Label>
								<Input id="lastName" type="text" {...register("lastName")} />
								{errors.lastName && (
									<p className="text-xs text-destructive">
										{errors.lastName.message}
									</p>
								)}
							</div>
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
						Already have account?
						<Link
							to={"/signin"}
							className="text-blue-600 hover:underline cursor-pointer"
						>
							Sign in
						</Link>
					</div>
					<div>
						{errors.root && (
							<p className="text-xs text-destructive">{errors.root.message}</p>
						)}
					</div>
				</CardContent>
				<CardFooter className="flex-col gap-2">
					<Button
						disabled={isSubmitting}
						form="signup-form"
						type="submit"
						className="w-full cursor-pointer active:scale-95"
					>
						{isSubmitting && <Loader className="mr-1" />}
						Sign up
					</Button>
				</CardFooter>
			</Card>
		</div>
	);
}
