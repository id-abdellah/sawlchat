import { create } from "zustand";
import { immer } from "zustand/middleware/immer";

type WsConnectionStatus = "CONNECTED" | "DISCONNECTED" | "CONNECTING";

type WebSocketStore = {
	status: WsConnectionStatus
}


export const useWebSocketStore = create<WebSocketStore>()(
	immer(
		() => ({
			status: "DISCONNECTED"
		})
	)
)

export function setWebSocketConnectionStatus(status: WsConnectionStatus) {
	useWebSocketStore.setState(s => {
		s.status = status
	})
}