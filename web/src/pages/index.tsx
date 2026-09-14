import DetailsPanel from "./panels/DetailsPanels";
import Sidebar from "./panels/Sidebar";
import ChatPanel from "./panels/ChatPanels";
import { useEffect } from "react";
import { connectWebSocket, disconnectWebSocket, subscribeToUserNotifications } from "@/lib/stompClient";
import { addMessage, incrementUnreadCount } from "@/store/messages.store";
import { useWebSocketStore } from "@/store/websocket.store";
import { useUIStore } from "@/store/ui.store";
import { useQueryClient } from "@tanstack/react-query";

export default function MainPage() {

	const wsConnStatus = useWebSocketStore(s => s.status);
	const queryClient = useQueryClient();

	useEffect(() => {
		connectWebSocket();
		if (wsConnStatus !== "CONNECTED") return;
		const subs = subscribeToUserNotifications(
			(message) => {
				if (message.type == "NOTIFICATION_MESSAGE_ARRIVED") {
					if (useUIStore.getState().choosedChatPanel?.id == message.payload.conversationId) return;
					addMessage(message.payload);
					incrementUnreadCount(message.payload.conversationId);
				} else if (message.type == "NOTIFICATION_CONVERSATION_ADDED") {
					queryClient.invalidateQueries({ queryKey: ["user conversations"] })
				}
			}
		)
		return () => { disconnectWebSocket(); subs.unsubscribe() };
	}, [wsConnStatus])

	return (
		<div className="flex h-dvh">
			<Sidebar className="bg-sidebar border-r p-2 border-r-sidebar-border max-h-full w-16 max-w-16" />
			<DetailsPanel className="bg-sidebar max-h-full p-2 overflow-x-scroll min-w-96 max-w-96 border-r border-muted" />
			<ChatPanel className="w-full min-w-2xl h-dvh max-h-dvh" />
		</div>
	);
}
