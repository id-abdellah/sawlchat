import { useQuery } from "@tanstack/react-query";
import { Api } from "@/lib/api";
import type { MeResponse } from "@/dto/MeResponse";
import type { ApiResponse } from "@/dto/ApiResponse";
import { Loader } from "lucide-react";
import ProfilePhoto from "./ProfilePhoto";

export default function SettingsPanel() {

	const { data, isLoading, isError } = useQuery({
		queryKey: ["me profile"],
		queryFn: () => Api.get<ApiResponse<MeResponse>>("/api/v1/user/me"),
		select: (data) => {
			return data.data
		}
	})

	if (isLoading) return <div><Loader className="animate-spin" /></div>;
	if (!data || isError) return <div className="text-destructive">Something went wrong!</div>

	return (
		<div>
			<ProfilePhoto profileUrl={data.profileUrl} />
		</div>
	)
}