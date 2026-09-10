import { API_URL } from "@/constants";
import { otherUser } from "@/pages/panels/DetailsPanels/ConversationsPanel/components/ConversationsList/Conversation";
import { Dialog, DialogContent } from "@/shared/components/ui/dialog";
import { useAuthStore } from "@/store/auth.store";
import { useUIStore } from "@/store/ui.store";
import GroupChatMembers from "./GroupChatMembers";

type Props = {
	open: boolean,
	onOpenChange: (open: boolean) => void
}

export default function ChatDetails({ open, onOpenChange }: Props) {
	const currentUser = useAuthStore(s => s.user!)
	const conversation = useUIStore(s => s.choosedChatPanel!)

	// other user
	const ous = () => {
		return otherUser(conversation, currentUser)
	}
	return (
		<Dialog open={open} onOpenChange={onOpenChange}>
			<DialogContent showCloseButton={false} className="max-h-100 overflow-y-auto">
				<div className="">
					<div className="space-y-4">
						<div className="*:size-20 *:rounded-full *:mx-auto">
							<img src={API_URL + "/uploads/profiles/" + (conversation.type == "PRIVATE" ? ous().profileUrl : conversation.profileUrl)} alt="" />
						</div>
						{
							conversation.type == "PRIVATE"
								?
								<div className="flex flex-col items-center gap-2">
									<span className="font-medium">~ {ous().firstName + " " + ous().lastName}</span>
									<span className="text-xs font-medium text-muted-foreground">{ous().email}</span>
								</div>
								:
								<div className="flex flex-col items-center gap-2">
									<span className="font-medium">{conversation.name}</span>
									<span className="text-xs font-medium text-muted-foreground">Group · {conversation.members.length} {conversation.members.length > 1 ? "members" : "member"}</span>
									<span className="text-muted-foreground">
										{
											conversation.description
												? conversation.description
												: <a className="text-primary hover:underline cursor-pointer">Add group description</a>
										}
									</span>
								</div>
						}
						{conversation.type == "GROUP" && <GroupChatMembers />}
					</div>
				</div>
			</DialogContent>
		</Dialog>
	)
}