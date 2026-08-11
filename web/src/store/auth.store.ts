
import { create } from "zustand";
import { immer } from "zustand/middleware/immer";
import { persist } from "zustand/middleware";

export type AuthStore = {
	auth: string | null
}

export const useAuthStore = create<AuthStore>()(
	persist(immer(() => ({
		auth: null
	})), { name: "user-auth" })
);

export function authStoreLogin(token: string) {
	useAuthStore.setState((s) => {
		s.auth = token
	})
}

export function authStoreLogout() {
	useAuthStore.setState(s => {
		s.auth = null
	})
}