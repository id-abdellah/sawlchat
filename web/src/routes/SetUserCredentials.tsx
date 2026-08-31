import type { ApiResponse } from "@/dto/ApiResponse";
import { meResponseSchema, type MeResponse } from "@/dto/MeResponse";
import { Api } from "@/lib/api";
import { authStoreLogout, authStoreSetUser } from "@/store/auth.store";
import { useQuery } from "@tanstack/react-query";
import { Navigate, Outlet } from "react-router";

export default function SetUserCredentials() {


	const { data, isLoading, isError } = useQuery({
		queryKey: ["me"],
		queryFn: () => Api.get<ApiResponse<MeResponse>>("/api/v1/user/me"),
	});

	if (isLoading) return <div>Verifying Credentials</div>

	if (isError || data?.message == "unauthorized") {
		authStoreLogout()
		return <Navigate to={"/signin"} replace />
	}

	if (data && meResponseSchema.safeParse(data.data)) {
		authStoreSetUser(data.data);
		if (!data.data.isEmailVerified) {
			return <Navigate to={"/verify-email"} />
		} else {
			return <Outlet />
		}
	}


}