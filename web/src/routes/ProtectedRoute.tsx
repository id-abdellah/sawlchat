import { useAuthStore } from "@/store/auth.store";
import { Navigate, Outlet } from "react-router";

export default function ProtectedRoute() {

	const authToken = useAuthStore((s) => s.authToken);

	if (!authToken) {
		return <Navigate to={"/signin"} replace />;
	}

	return <Outlet />;
}
