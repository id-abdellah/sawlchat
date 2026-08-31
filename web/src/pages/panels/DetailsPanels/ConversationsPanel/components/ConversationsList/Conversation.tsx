import { API_URL } from "@/constants"
import type { Conversation, ConversationMember } from "@/dto/ConversationDTOs"
import { useAuthStore, type AuthStore } from "@/store/auth.store"
import { uiStoreSetChatPanel } from "@/store/ui.store"

type Props = {
	conversation: Conversation
}

export default function ConversationComp({ conversation }: Props) {

	const currentUser = useAuthStore(s => s.user!)

	function otherUserHandler() {
		return otherUser(conversation, currentUser)
	}

	return (
		<div onClick={() => uiStoreSetChatPanel(conversation)} className="flex items-center gap-2 p-3 cursor-pointer rounded-md hover:bg-accent">
			<div className="size-8 *:rounded-full">
				{
					conversation.type == "PRIVATE"
						? <img src={API_URL + "/uploads/profiles/" + otherUserHandler().profileUrl} alt="" />
						: <img src={API_URL + "/uploads/group-profiles/" + conversation.profileUrl} alt="" />
				}
			</div>
			<div className="font-medium">{otherUserHandler().firstName + " " + otherUserHandler().lastName}</div>
		</div>
	)
}


export function otherUser(conversation: Conversation, currentUser: NonNullable<AuthStore["user"]>): ConversationMember {
	const otherUserIndex = conversation.members.findIndex(u => u.email != currentUser.email)
	return conversation.members[otherUserIndex];
}
