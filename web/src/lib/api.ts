import type { ApiResponse } from "@/dto/ApiResponse";
import { useAuthStore } from "@/store/auth.store";

const API_URL: string = import.meta.env.VITE_API_URL;

export class Api {

	private static BEARER_ = "Bearer ";

	public static async get<ResponseType extends ApiResponse<any>>(path: string): Promise<ResponseType> {
		const token: string | null = useAuthStore.getState().authToken
		const res = await fetch(API_URL + path, {
			method: "GET",
			headers: {
				"Content-Type": "application/json",
				"Authorization": this.BEARER_ + token,
			},
		});
		const data = (await res.json()) as ApiResponse<any>;
		if (!res.ok) throw new Error(data.message);
		return data as ResponseType;
	}

	public static async post<ResponseType, BodyType>(path: string, body: BodyType): Promise<ResponseType> {
		const token: string | null = useAuthStore.getState().authToken;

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
