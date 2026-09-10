import { API_URL } from "@/constants"
import type { MeResponse } from "@/dto/MeResponse"
import type { WsChatMessageResponse } from "@/dto/WsChatMessage"
import { useAuthStore } from "@/store/auth.store"
import { useUIStore } from "@/store/ui.store"


type Props = {
	msg: WsChatMessageResponse
}

export default function MessageBox({ msg }: Props) {
	const currentUser = useAuthStore(s => s.user!)
	const conversation = useUIStore(s => s.choosedChatPanel!)
	const isMsgMine = isMsgBelongsToMe(currentUser, msg.sender);

	return (
		<div
			data-ismine={isMsgMine}
			className="
				group
				w-fit 
				max-w-[40%] 
				data-[ismine=true]:ml-auto
				flex
				gap-1
				data-[ismine=true]:flex-row-reverse
			"
		>
			{
				conversation.type == "GROUP" &&
				<div>
					<img
						className="size-5 rounded-full"
						src={API_URL + "/uploads/profiles/" + msg.sender.profileUrl}
						alt="" />
				</div>
			}
			<div
				className="
				p-2
				text-sm
				rounded-md
				group-data-[ismine=false]:bg-accent
				group-data-[ismine=true]:text-primary-foreground
				group-data-[ismine=true]:bg-primary 
				"
			>
				{msg.content}
			</div>
		</div>
	)
}


export function isMsgBelongsToMe(currentUser: MeResponse, msgSender: WsChatMessageResponse["sender"]): boolean {
	return currentUser.email === msgSender.email;
}