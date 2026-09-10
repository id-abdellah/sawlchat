import type { ApiResponse } from "@/dto/ApiResponse";
import type { Conversation } from "@/dto/ConversationDTOs";
import { Api } from "@/lib/api";
import { useQuery } from "@tanstack/react-query";
import ConversationComp from "./Conversation";

export default function ConversationsList() {
	const { data, isLoading } = useQuery({
		queryKey: ["user conversations"],
		queryFn: () => Api.get<ApiResponse<Conversation[]>>("/api/v1/conversation/all")
	})
	if (isLoading) return <div>Loading ...</div>;

	if (!data) return <div>something went wrong</div>;

	return (
		<div>
			<div className="space-y-1 mt-4">
				{data.data.map(conversation => {
					return <ConversationComp conversation={conversation} key={conversation.id} />
				})}
			</div>
		</div>
	)
}