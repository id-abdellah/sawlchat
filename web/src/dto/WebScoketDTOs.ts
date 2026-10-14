import type { WsEvent as WsEventGenerated } from "@/api/generated"


export type WsEvent<T> = {
	type: WsEventGenerated["type"],
	payload: T
}