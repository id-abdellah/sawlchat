import type { ApiResponse } from "@/dto/ApiResponse";
import { Api } from "@/api/api";
import { useQuery } from "@tanstack/react-query";
import ConversationComp from "./Conversation";
import type { ConversationResponse } from "@/api/generated";

export default function ConversationsList() {
	const { data, isLoading } = useQuery({
		queryKey: ["user conversations"],
		queryFn: () => Api.get<ApiResponse<ConversationResponse[]>>("/api/v1/conversation")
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