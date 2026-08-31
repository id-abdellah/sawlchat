
import { create } from "zustand";
import { immer } from "zustand/middleware/immer";
import { persist } from "zustand/middleware";
import type { MeResponse } from "@/dto/MeResponse";
import { useUIStore } from "./ui.store";

export type AuthStore = {
	authToken: string | null,
	user: MeResponse | null
}

export const useAuthStore = create<AuthStore>()(
	persist(immer(() => ({
		authToken: null,
		user: null
	})), { name: "user-auth" })
);

export function authStoreSetUser(user: MeResponse) {
	useAuthStore.setState(s => {
		s.user = user
	})
}

export function authStoreLogin(token: string) {
	useAuthStore.setState((s) => {
		s.authToken = token
	})
}

export function authStoreLogout() {
	useAuthStore.setState(s => {
		s.authToken = null;
		s.user = null
	})
	useUIStore.setState(s => {
		s.choosedChatPanel = null
	})
}