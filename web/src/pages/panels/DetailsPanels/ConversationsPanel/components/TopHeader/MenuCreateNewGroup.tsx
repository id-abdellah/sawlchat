import type { ApiResponse } from "@/dto/ApiResponse";
import type { CreateConversationRequest } from "@/dto/ConversationDTOs";
import { Api } from "@/lib/api";
import { Button } from "@/shared/components/ui/button";
import { Dialog, DialogContent, DialogHeader, DialogTitle } from "@/shared/components/ui/dialog";
import { Input } from "@/shared/components/ui/input";
import { Label } from "@/shared/components/ui/label";
import { useMutation, useQueryClient } from "@tanstack/react-query";
import { Loader } from "lucide-react";
import { useState } from "react";
import { toast } from "sonner";

type Props = {
	open: boolean,
	onOpenChange: (open: boolean) => void
}

export default function MenuCreateNewGroupDialog({ open, onOpenChange }: Props) {
	const queryClient = useQueryClient();
	const [groupName, setGroupName] = useState("");
	const [groupDescription, setGroupDescription] = useState("");

	const { mutate, isPending } = useMutation({
		mutationFn: () => {
			const body: CreateConversationRequest = {
				name: groupName,
				description: groupDescription,
				type: "GROUP",
				usersId: []
			}
			return Api.post<ApiResponse<void>, CreateConversationRequest>("/api/v1/conversation", body);
		},
		onSuccess: () => {
			toast.success("Group has been created!");
			queryClient.invalidateQueries({
				queryKey: ["user conversations"]
			})
			onOpenChange(false);
		},
	});

	return (
		<Dialog open={open} onOpenChange={onOpenChange}>
			<DialogContent>
				<DialogHeader>
					<DialogTitle>Create new group chat</DialogTitle>
				</DialogHeader>
				<div>
					<div className="space-y-4 *:space-y-2">
						<div>
							<Label htmlFor="groupName">Name</Label>
							<Input
								id="groupName"
								placeholder="Enter group name ..."
								value={groupName}
								onChange={e => setGroupName(e.target.value)} />
						</div>
						<div>
							<Label htmlFor="groupDesc">Description</Label>
							<Input
								id="groupDesc"
								placeholder="Enter group description ..."
								value={groupDescription}
								onChange={e => setGroupDescription(e.target.value)} />
						</div>
						<div className="flex justify-end *:cursor-pointer *:w-fit">
							<Button onClick={() => mutate()} disabled={isPending}>
								{isPending && <Loader className="animate-spin" />} Create
							</Button>
						</div>
					</div>
				</div>
			</DialogContent>
		</Dialog>
	)
}