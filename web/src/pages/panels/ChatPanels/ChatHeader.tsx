import { API_URL } from "@/constants"
import { useAuthStore } from "@/store/auth.store"
import { otherUser } from "../DetailsPanels/ConversationsPanel/components/ConversationsList/Conversation"
import { EllipsisVertical, Phone, Video } from "lucide-react"
import { Button } from "@/shared/components/ui/button"
import { useUIStore } from "@/store/ui.store"

export default function ChatHeader() {

	const currentUser = useAuthStore(s => s.user!);

	const conversation = useUIStore(s => s.choosedChatPanel!);

	function otherUserHandler() {
		return otherUser(conversation, currentUser)
	}

	return (
		<div className="flex items-center justify-between p-3 bg-sidebar border-b border-muted">
			<div className="flex items-center gap-3">
				<div className="size-8 *:rounded-full">
					<img src={API_URL + "/uploads/profiles/" + otherUserHandler().profileUrl} alt="" />
				</div>
				<div>{otherUserHandler().firstName + " " + otherUserHandler().lastName}</div>
			</div>
			<div className="*:bg-transparent *:hover:bg-accent *:cursor-pointer">
				<Button size={"icon-sm"}><Video /></Button>
				<Button size={"icon-sm"}><Phone /></Button>
				<Button size={"icon-sm"}><EllipsisVertical /></Button>
			</div>
		</div>
	)
}