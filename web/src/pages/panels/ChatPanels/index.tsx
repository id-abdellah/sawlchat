import { useUIStore } from "@/store/ui.store"
import ChatHeader from "./ChatHeader";
import ChatArea from "./ChatArea";
import ChatInput from "./ChatInput";


type Props = {
	className?: string
}

export default function ChatPanel({ className }: Props) {
	const choosedChatPanel = useUIStore(s => s.choosedChatPanel)

	if (!choosedChatPanel) return <div>no chat choosed</div>;

	return (
		<div className={className} >
			<div className="h-full flex flex-col *:nth-[2]:flex-1 *:nth-[2]:overflow-y-auto">
				<ChatHeader />
				<ChatArea />
				<ChatInput />
			</div>
		</div>
	)
}