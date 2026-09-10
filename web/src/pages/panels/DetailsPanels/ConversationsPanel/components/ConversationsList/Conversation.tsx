import { API_URL } from "@/constants"
import type { Conversation, ConversationMember } from "@/dto/ConversationDTOs"
import { useAuthStore, type AuthStore } from "@/store/auth.store"
import { useMessagesStore } from "@/store/messages.store"
import { uiStoreSetChatPanel } from "@/store/ui.store"

type Props = {
	conversation: Conversation
}

export default function ConversationComp({ conversation }: Props) {

	const currentUser = useAuthStore(s => s.user!)
	const unreadCounts = useMessagesStore(s => s.unreadCountsByConversationId[conversation.id])


	function otherUserHandler() {
		return otherUser(conversation, currentUser)
	}

	return (
		<div onClick={() => uiStoreSetChatPanel(conversation)} className="flex items-center gap-2 p-3 cursor-pointer rounded-md hover:bg-accent">
			<div className="size-8 *:rounded-full">
				{
					conversation.type == "PRIVATE"
						? <img src={API_URL + "/uploads/profiles/" + otherUserHandler().profileUrl} alt="" />
						: <img src={API_URL + "/uploads/profiles/" + conversation.profileUrl} alt="" />
				}
			</div>
			<div className="flex gap-2 items-center">
				<span className="font-medium">
					{
						conversation.type == "PRIVATE"
							? otherUserHandler().firstName + " " + otherUserHandler().lastName
							: conversation.name
					}
				</span>
				{
					unreadCounts && unreadCounts > 0
						?
						<span className="bg-green-600 p-1 h-4 min-w-4 rounded-full text-[8px] grid place-content-center">
							{unreadCounts}
						</span>
						: ""
				}
			</div>
		</div>
	)
}


export function otherUser(conversation: Conversation, currentUser: NonNullable<AuthStore["user"]>): ConversationMember {
	const otherUserIndex = conversation.members.findIndex(u => u.email != currentUser.email)
	return conversation.members[otherUserIndex];
}
