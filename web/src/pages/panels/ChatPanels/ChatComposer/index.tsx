import type { MessageRequest } from "@/dto/WsChatMessageDTOs";
import { sendMessage } from "@/lib/stompClient";
import { Button } from "@/shared/components/ui/button";
import { Input } from "@/shared/components/ui/input";
import { useUIStore } from "@/store/ui.store";
import { Paperclip, SendHorizontal } from "lucide-react";
import { useState } from "react";
import EmojiPicker from "./EmojiPicker";

export default function ChatComposer() {
	const choosedChatPanel = useUIStore(s => s.choosedChatPanel!);

	const [inputValue, setInputValue] = useState<string>("")

	const handleEmojiClick = (emoji: string) => {
		setInputValue(prev => prev + emoji)
	}

	const buildMsg: () => MessageRequest = () => {
		const msg: MessageRequest = {
			content: inputValue,
			type: "TEXT",
			conversationId: choosedChatPanel.id,
		}
		return msg;
	}

	return <div className="p-2">
		<div className="flex items-center gap-2 bg-sidebar p-2 rounded-md [&_button]:cursor-pointer">

			<Button size={"icon-sm"} className="bg-transparent hover:bg-accent"><Paperclip /></Button>

			<EmojiPicker handleEmojiClick={handleEmojiClick} />

			<Input
				placeholder="type a message ..."
				className="bg-transparent border-none focus:ring-1!"
				onChange={(e) => setInputValue(e.target.value)}
				value={inputValue} />

			<Button
				size={"icon-sm"}
				className="bg-primary"
				onClick={() => {
					sendMessage(buildMsg());
					setInputValue("")
				}}
			>
				<SendHorizontal />
			</Button>
		</div>
	</div>
}
