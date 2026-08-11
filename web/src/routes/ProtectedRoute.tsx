import { useAuthStore } from "@/store/auth.store";
import { Navigate, Outlet } from "react-router";

export default function ProtectedRoute() {
	const token = useAuthStore((s) => s.auth);
	if (!token)
		return (
			<Navigate to={"/signin"} replace state={{ message: "unauthorized" }} />
		);
	return <Outlet />;
}
