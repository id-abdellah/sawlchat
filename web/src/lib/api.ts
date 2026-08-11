import type { ApiResponse } from "@/dto/ApiResponse";
import { useAuthStore } from "@/store/auth.store";

const API_URL: string = import.meta.env.VITE_API_URL;

export class Api {

	public static BEARER_ = "Bearer ";

	public static async get<T>(path: string): Promise<ApiResponse<T>> {
		const token: string | null = useAuthStore.getState().auth
		const res = await fetch(API_URL + path, {
			method: "GET",
			headers: {
				"Content-Type": "application/json",
				"Authorization": this.BEARER_ + token,
			},
		});
		const data = (await res.json()) as ApiResponse<T>;
		if (!res.ok) throw new Error(data.message);
		return data;
	}

	public static async post<ResponseType, BodyType>(path: string, body: BodyType): Promise<ResponseType> {
		const token: string | null = useAuthStore.getState().auth;

		const res = await fetch(API_URL + path, {
			method: "POST",
			headers: {
				"Content-Type": "application/json",
				"Authorization": this.BEARER_ + token,
			},
			body: JSON.stringify(body)
		});
		const data = (await res.json()) as ApiResponse<any>;
		if (!res.ok) throw new Error(data.message);
		return data as ResponseType
	}
}
