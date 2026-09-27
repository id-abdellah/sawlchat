import type { ApiResponse } from "@/dto/ApiResponse";
import { Api } from "@/api/api";
import { useAuthStore } from "@/store/auth.store"
import { useMutation, useQueryClient } from "@tanstack/react-query";
import { Loader } from "lucide-react";
import { toast } from "sonner";
import { API_URL } from "@/constants";
import type { CreateConversationRequest, UserSummaryResponse } from "@/api/generated";

type Props = {
	foundUser: UserSummaryResponse
}

export default function FoundUser({ foundUser }: Props) {

	const currentUser = useAuthStore(s => s.user);
	const queryClient = useQueryClient();

	const { mutate, isPending } = useMutation({
		mutationFn: () => {
			const body: CreateConversationRequest = {
				type: "PRIVATE",
				usersId: [foundUser.id]
			}
			return Api.post<ApiResponse<void>, CreateConversationRequest>("/api/v1/conversation", body)
		},
		onSuccess: () => {
			toast.success("Conversation added");
			queryClient.invalidateQueries({
				queryKey: ["user conversations"]
			})
		},
		onError: (error) => {
			toast.error(error.message)
		}
	})

	function addConversationHandler(): void {
		if (currentUser?.email == foundUser.email) {
			toast.error("This is you!")
			return;
		};
		mutate()
	}
	console.log(foundUser)
	return (
		<div
			onClick={addConversationHandler}
			className="*:select-none flex items-center justify-between mt-4 cursor-pointer hover:bg-accent p-2 rounded-lg">
			<div className="flex items-center gap-3">
				<div className="w-8 rounded-full overflow-hidden">
					<img src={API_URL + foundUser.profileUrl} />
				</div>
				<div>
					<p className="font-medium">{foundUser.firstName} {foundUser.lastName}</p>
					<p className="text-xs text-muted-foreground">{foundUser.email}</p>
				</div>
			</div>
			<div>
				{
					isPending && <Loader className="animate-spin size-5" />
				}
			</div>
		</div>
	)
}