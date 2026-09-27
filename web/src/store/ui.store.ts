import type { ConversationResponse } from "@/api/generated";
import { create } from "zustand";
import { persist } from "zustand/middleware";
import { immer } from "zustand/middleware/immer";

export type UIStore = {
	choosedDetailsPanel: "settings" | "conversations" | "calls";
	choosedChatPanel: ConversationResponse | null;
	theme: "dark" | "light";
}

export const useUIStore = create<UIStore>()(
	persist(immer(() => ({
		choosedChatPanel: null,
		choosedDetailsPanel: "conversations",
		theme: "dark"
	})), {
		name: "user-ui-state",
		partialize: (state) => ({
			choosedDetailsPanel: state.choosedDetailsPanel,
			theme: state.theme
		})
	})
);


export function uiStoreSetDetailPanel(panel: UIStore["choosedDetailsPanel"]) {
	useUIStore.setState(s => {
		s.choosedDetailsPanel = panel
	})
}

export function uiStoreSetChatPanel(chatPanel: ConversationResponse) {
	useUIStore.setState(s => {
		s.choosedChatPanel = chatPanel
	})
}

export function uiStoreToggleTheme() {
	useUIStore.setState(s => {
		s.theme = useUIStore.getState().theme == "dark" ? "light" : "dark"
	})
}