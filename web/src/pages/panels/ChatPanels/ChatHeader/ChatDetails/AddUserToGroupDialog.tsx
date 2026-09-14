import { API_URL } from "@/constants";
import type { ApiResponse } from "@/dto/ApiResponse";
import type { AddUsersToGroupConversationRequest } from "@/dto/ConversationDTOs";
import type { UserSearchResponse } from "@/dto/UserSearchResponse";
import { Api } from "@/lib/api";
import { Button } from "@/shared/components/ui/button";
import { Dialog, DialogContent, DialogDescription, DialogTrigger } from "@/shared/components/ui/dialog";
import { Input } from "@/shared/components/ui/input";
import { useUIStore } from "@/store/ui.store";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { Loader, Plus } from "lucide-react";
import { useState } from "react";
import { toast } from "sonner";
import z from "zod";

export default function AddUserToGroupDialog() {
	const conversationId = useUIStore(s => s.choosedChatPanel!.id!)
	const queryClient = useQueryClient();
	const [emailSearch, setEmailSearch] = useState<string>("")

	const isValidEmail = (email: string) => {
		return z.email().safeParse(email).success
	}

	const { data: apiResponse, isLoading } = useQuery({
		queryFn: () => Api.get<ApiResponse<UserSearchResponse[]>>(`/api/v1/user/search?email=${emailSearch}`),
		queryKey: ["user search", emailSearch],
		enabled: isValidEmail(emailSearch)
	});


	const { mutate, isPending } = useMutation({
		mutationFn: (userId: number) => {
			const body: AddUsersToGroupConversationRequest = {
				conversationId: conversationId,
				idList: [userId]
			};
			return Api.post<ApiResponse<void>, AddUsersToGroupConversationRequest>(`/api/v1/conversation/${conversationId}/members`, body)
		},
		onSuccess: () => {
			queryClient.invalidateQueries({ queryKey: ["user conversations"] })
			toast.success("User added successfuly!")
		},
		onError: (error) => {
			toast.error("Something went wrong: " + error.message)
		}
	})

	return (
		<Dialog>
			<DialogTrigger asChild>
				<Button size={"icon-xs"} className="bg-transparent cursor-pointer hover:bg-accent" title="Add new member"><Plus /></Button>
			</DialogTrigger>
			<DialogContent>
				<DialogDescription>Search by user email to add new chat</DialogDescription>
				<div>
					<div>
						<Input placeholder="Search by user email" value={emailSearch} onChange={(e) => setEmailSearch(e.target.value)} />
					</div>
					<div>
						{
							!isValidEmail(emailSearch) && emailSearch && <p className="text-destructive mt-4 text-center">Please enter a valid email address!</p>
						}
						{
							isLoading && <div className="mt-4 flex justify-center"><Loader className="animate-spin" /></div>
						}
						{
							apiResponse
								? apiResponse.data.map(user => {
									return (
										<div
											key={user.id}
											onClick={() => mutate(user.id)}
											className="*:select-none flex items-center justify-between mt-4 cursor-pointer hover:bg-accent p-2 rounded-lg">
											<div className="flex items-center gap-3">
												<div className="w-8 rounded-full overflow-hidden">
													<img src={`${API_URL}${user.profileUrl}`} />
												</div>
												<div>
													<p className="font-medium">{user.firstName} {user.lastName}</p>
													<p className="text-xs text-muted-foreground">{user.email}</p>
												</div>
											</div>
											<div>
												{
													isPending && <Loader className="animate-spin size-5" />
												}
											</div>
										</div>
									)
								})
								: ""
						}
					</div>
				</div>
			</DialogContent>
		</Dialog>
	)
}

// export default function AddUserToGroupDialog() {
// 	return (
// 		<Dialog>
// 			<DialogTrigger>
// 				<Button size={"icon-xs"} className="bg-transparent cursor-pointer hover:bg-accent" title="Add new member"><Plus /></Button>
// 			</DialogTrigger>
// 			<DialogContent showCloseButton={false}>
// 				<DialogDescription>Search user by email</DialogDescription>
// 				<div>
// 					<Input type="text" placeholder="search..." />
// 				</div>
// 			</DialogContent>
// 		</Dialog>
// 	)
// }