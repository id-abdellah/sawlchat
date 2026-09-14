import type { ApiResponse } from "@/dto/ApiResponse";
import type { WsChatMessageResponse } from "@/dto/WsChatMessageDTOs";
import { Api } from "@/lib/api";
import { subscribeToConversation } from "@/lib/stompClient";
import { addMessage, loadMessages, useMessagesStore } from "@/store/messages.store";
import { useUIStore } from "@/store/ui.store";
import { useWebSocketStore } from "@/store/websocket.store";
import { useQuery } from "@tanstack/react-query";
import { useEffect, useRef } from "react";
import MessageBox from "./MessageBox";

export default function ChatArea() {
	const choosedChatPanel = useUIStore(s => s.choosedChatPanel!);
	const wsConnStatus = useWebSocketStore(s => s.status);

	const messagesByConversationId = useMessagesStore(s => s.messagesByConversationId[choosedChatPanel.id]);

	const chatContainerRef = useRef<HTMLDivElement>(null)

	const scrollToBottom = () => {
		if (!chatContainerRef.current) return
		chatContainerRef.current.scrollTo({
			top: chatContainerRef.current.scrollHeight,
			behavior: "smooth"
		})
	}

	useEffect(() => {
		scrollToBottom();
	}, [messagesByConversationId?.length])

	const { data } = useQuery({
		queryKey: ["conversation", choosedChatPanel.id, "messages"],
		queryFn: () => Api.get<ApiResponse<WsChatMessageResponse[]>>(`/api/v1/conversation/${choosedChatPanel.id}/messages`),
	});


	// takes the response messages from the api and replaces them in messages store
	// but only if there is no message before.
	useEffect(() => {
		if (!data) return;
		const existingMessages = useMessagesStore.getState().messagesByConversationId[choosedChatPanel.id];
		if (!existingMessages) loadMessages(choosedChatPanel.id, data.data)
	}, [data, choosedChatPanel.id])

	// this useEffect subscribes to the currently opened conversation.
	// and calls "addMessage" messagesStore function, when a new message arrived.
	useEffect(() => {
		if (wsConnStatus !== "CONNECTED") return;
		const subscription = subscribeToConversation(
			choosedChatPanel.id,
			(message) => {
				addMessage(message.payload);
			}
		);
		return () => subscription.unsubscribe();
	}, [choosedChatPanel.id, wsConnStatus])

	return (
		<div className="p-4" ref={chatContainerRef}>
			<div className="space-y-2">
				{messagesByConversationId && messagesByConversationId.map(msg => {
					return <MessageBox msg={msg} key={msg.id} />
				})}
			</div>
		</div>
	)
}