import { useUIStore } from "@/store/ui.store"
import ChatArea from "./ChatArea";
import ChatComposer from "./ChatComposer";
import ChatHeader from "./ChatHeader";


type Props = {
	className?: string
}

export default function ChatPanel({ className }: Props) {
	const conversation = useUIStore(s => s.choosedChatPanel);

	return (
		<div className={className} >
			{
				!conversation
					? <div>no chat choosed</div>
					:
					<div className="h-full flex flex-col *:nth-[2]:flex-1 *:nth-[2]:overflow-y-auto">
						<ChatHeader />
						<ChatArea />
						<ChatComposer />
					</div>
			}
		</div>
	)
}