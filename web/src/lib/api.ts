import type { ApiResponse } from "@/dto/ApiResponse";
import { useAuthStore } from "@/store/auth.store";

const API_URL: string = import.meta.env.VITE_API_URL;

export class Api {

	private static BEARER_ = "Bearer ";

	public static async get<ResponseType>(path: string): Promise<ResponseType> {
		const token: string | null = useAuthStore.getState().authToken
		const res = await fetch(API_URL + path, {
			method: "GET",
			headers: {
				"Accept": "application/json",
				"Authorization": this.BEARER_ + token,
			},
		});
		const data = (await res.json()) as ApiResponse<unknown>;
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
		const data = (await res.json()) as ApiResponse<unknown>;
		if (!res.ok) throw new Error(data.message);
		return data as ResponseType
	}

	public static async upload<ResponseType>(path: string, method: "PATCH" | "POST", formData: FormData): Promise<ResponseType> {
		const token: string | null = useAuthStore.getState().authToken;

		const res = await fetch(API_URL + path, {
			method: method,
			headers: {
				"Authorization": this.BEARER_ + token
			},
			body: formData
		});

		const data = await res.json() as ApiResponse<unknown>;
		if (!res.ok) throw new Error(data.message);
		return data as ResponseType
	}
}
