
import { API_URL } from "@/constants";
import type { WsChatMessageRequest, WsChatMessageResponse, WsMessageWrapper } from "@/dto/WsChatMessageDTOs";
import { useAuthStore } from "@/store/auth.store";
import { setWebSocketConnectionStatus } from "@/store/websocket.store";
import { Client, type IMessage, type StompSubscription } from "@stomp/stompjs";
import SockJs from "sockjs-client";


export const wsClient = new Client({
	webSocketFactory: () => new SockJs(API_URL + "/ws"),
	reconnectDelay: 5000,
	connectHeaders: {
		Authorization: `Bearer ${useAuthStore.getState().authToken}`
	},
	onConnect: () => {
		console.log("websocket connected!");
		setWebSocketConnectionStatus("CONNECTED");
	},
	onDisconnect: () => {
		console.log("websocket disconnected!");
		setWebSocketConnectionStatus("DISCONNECTED");
	},
	onWebSocketClose: () => {
		setWebSocketConnectionStatus("DISCONNECTED");
	},
	onStompError: (frame) => {
		console.error("stomp error: " + frame.headers["message"]);
		console.error(frame.body)
	},
})


export function connectWebSocket() {
	if (wsClient.active) return;
	wsClient.activate();
	setWebSocketConnectionStatus("CONNECTING");
}

export async function disconnectWebSocket() {
	await wsClient.deactivate();
	setWebSocketConnectionStatus("DISCONNECTED");
}

export function subscribeToConversation(conversationId: number, cb: (message: WsMessageWrapper<WsChatMessageResponse>) => void): StompSubscription {
	return wsClient.subscribe(
		`/topic/conversation/${conversationId}/messages`,
		(message: IMessage) => {
			const chatMessage = JSON.parse(message.body) as WsMessageWrapper<WsChatMessageResponse>;
			cb(chatMessage);
		}
	);
}

export function subscribeToUserNotifications(cb: (message: WsMessageWrapper<WsChatMessageResponse>) => void): StompSubscription {
	return wsClient.subscribe(
		"/user/queue/notifications",
		(message: IMessage) => {
			const chatMessage = JSON.parse(message.body) as WsMessageWrapper<WsChatMessageResponse>;
			cb(chatMessage);
		}
	)
}

export function sendMessage(message: WsChatMessageRequest) {
	wsClient.publish({
		destination: "/app/chat",
		body: JSON.stringify(message)
	})
}