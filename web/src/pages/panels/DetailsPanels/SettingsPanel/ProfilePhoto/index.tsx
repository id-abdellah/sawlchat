import { API_URL } from "@/constants"
import type { ApiResponse } from "@/dto/ApiResponse"
import { Api } from "@/api/api"
import FilePicker from "@/shared/FilePicker"
import { useMutation, useQueryClient } from "@tanstack/react-query"
import { ImageUp, Loader2 } from "lucide-react"
import { toast } from "sonner"

type Props = {
	profileUrl: string
}

export default function ProfilePhoto({ profileUrl }: Props) {

	const queryClient = useQueryClient();

	const { mutate, isPending } = useMutation({
		mutationFn: (formData: FormData) => Api.upload<ApiResponse<String>>("/api/v1/user/me/profile-image", "PATCH", formData),
		onSuccess: () => {
			queryClient.invalidateQueries({ queryKey: ["me profile"] });
			toast.success("Photo profile updated successfuly! It will take effect in your next page reload.")
		},
		onError: (error) => {
			toast.error("Something went wrong. " + error.message)
		}
	})

	function handleSelectedFiles(files: File[]) {
		const formData = new FormData();
		formData.append("file", files[0]);
		mutate(formData);
	}

	return (
		<div>
			<FilePicker disabled={isPending} accept="image/jpeg,image/png,image/webp" onFilesSelected={handleSelectedFiles}>
				<div className="group size-35 mx-auto rounded-md overflow-hidden mt-6 cursor-pointer relative">
					<img className="max-w-full" src={API_URL + profileUrl} alt="" />
					{/* when hover */}
					<div className="w-full h-full absolute top-0 left-0 grid place-content-center bg-accent opacity-0 group-hover:opacity-35 transition">
						<ImageUp />
					</div>
					{/* when upload loading */}
					<div
						data-visible={isPending}
						className="w-full h-full absolute top-0 left-0 opacity-0 bg-accent grid place-content-center data-[visible=true]:opacity-40">
						<Loader2 className="animate-spin" />
					</div>
				</div>
			</FilePicker>
		</div>
	)
}