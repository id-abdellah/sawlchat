import { API_URL } from "@/constants"
import { useAuthStore } from "@/store/auth.store"
import { EllipsisVertical, Phone, Video } from "lucide-react"
import { Button } from "@/shared/components/ui/button"
import { useUIStore } from "@/store/ui.store"
import { otherUser } from "../../DetailsPanels/ConversationsPanel/components/ConversationsList/Conversation"
import { useEffect, useState } from "react"
import { resetUnreadCount } from "@/store/messages.store"
import ChatDetails from "./ChatDetails"

export default function ChatHeader() {

	const currentUser = useAuthStore(s => s.user!);
	const conversation = useUIStore(s => s.choosedChatPanel!);

	const [chatDetailsDialogOpen, setChatDetailsDialogOpen] = useState<boolean>(false)

	useEffect(() => {
		resetUnreadCount(conversation.id)
	}, [conversation.id])

	function otherUserHandler() {
		return otherUser(conversation, currentUser)
	}

	return (
		<div className="flex items-center justify-between p-3 bg-sidebar border-b border-muted">
			<div className="flex items-center gap-3 cursor-pointer" onClick={() => setChatDetailsDialogOpen(true)}>
				<div className="size-8 *:rounded-full">
					{
						conversation.type == "PRIVATE"
							? <img src={API_URL + "/uploads/profiles/" + otherUserHandler().profileUrl} alt="" />
							: <img src={API_URL + "/uploads/profiles/" + conversation.profileUrl} alt="" />
					}
				</div>
				<div>
					{
						conversation.type == "PRIVATE"
							? otherUserHandler().firstName + " " + otherUserHandler().lastName
							: conversation.name
					}
				</div>
			</div>
			<div className="*:bg-transparent *:hover:bg-accent *:cursor-pointer">
				<Button size={"icon-sm"}><Video /></Button>
				<Button size={"icon-sm"}><Phone /></Button>
				<Button size={"icon-sm"}><EllipsisVertical /></Button>
			</div>
			<ChatDetails open={chatDetailsDialogOpen} onOpenChange={setChatDetailsDialogOpen} />
		</div>
	)
}