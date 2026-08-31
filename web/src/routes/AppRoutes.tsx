import MainPage from "@/pages";
import SigninPage from "@/pages/auth/SigninPage";
import SignupPage from "@/pages/auth/SignupPage";
import NotFound from "@/pages/NotFound";
import { Route, Routes } from "react-router";
import ProtectedRoute from "./ProtectedRoute";
import VerifyEmailPage from "@/pages/auth/VerifyEmailPage";
import SetUserCredentials from "./SetUserCredentials";

export default function AppRoutes() {
	return (
		<div>
			<Routes>
				<Route element={<ProtectedRoute />}>
					<Route element={<SetUserCredentials />}>
						<Route path="/" element={<MainPage />} />
					</Route>
				</Route>
				<Route path="/signin" element={<SigninPage />} />
				<Route path="/signup" element={<SignupPage />} />
				<Route path="/verify-email" element={<VerifyEmailPage />} />
				<Route path="*" element={<NotFound />} />
			</Routes>
		</div>
	);
}
