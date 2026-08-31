import type { ApiResponse } from "@/dto/ApiResponse";
import type { AddPrivateConversationRequest } from "@/dto/ConversationDTOs";
import type { UserSearchResponse } from "@/dto/UserSearchResponse"
import { Api } from "@/lib/api";
import { useAuthStore } from "@/store/auth.store"
import { useMutation } from "@tanstack/react-query";
import { Loader } from "lucide-react";
import { toast } from "sonner";

type Props = {
	foundUser: UserSearchResponse
}

export default function FoundUser({ foundUser }: Props) {

	const currentUser = useAuthStore(s => s.user);

	const { mutate, isPending } = useMutation({
		mutationFn: () => Api.post<ApiResponse<void>, AddPrivateConversationRequest>("/api/v1/conversation/private", { with: foundUser.email }),
		onSuccess: () => {
			toast.success("Conversation added")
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

	return (
		<div
			onClick={addConversationHandler}
			className="*:select-none flex items-center justify-between mt-4 cursor-pointer hover:bg-accent p-2 rounded-lg">
			<div className="flex items-center gap-3">
				<div className="w-8 rounded-full overflow-hidden">
					<img src={`${import.meta.env.VITE_API_URL}/uploads/profiles/${foundUser.profileUrl}`} />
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