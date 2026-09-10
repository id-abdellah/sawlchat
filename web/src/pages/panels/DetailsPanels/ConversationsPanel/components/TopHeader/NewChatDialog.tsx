import type { ApiResponse } from "@/dto/ApiResponse";
import type { UserSearchResponse } from "@/dto/UserSearchResponse";
import { Api } from "@/lib/api";
import { Button } from "@/shared/components/ui/button";
import { Dialog, DialogContent, DialogDescription, DialogHeader, DialogTitle, DialogTrigger } from "@/shared/components/ui/dialog";
import { Input } from "@/shared/components/ui/input";
import { useQuery } from "@tanstack/react-query";
import { Loader, MessageSquarePlus } from "lucide-react";
import { useState } from "react";
import z from "zod";
import FoundUser from "./NewChatDialogFoundUser";


export default function NewChatDialoge() {

	const [emailSearch, setEmailSearch] = useState<string>("")

	const isValidEmail = (email: string) => {
		return z.email().safeParse(email).success
	}

	const { data: apiResponse, isLoading } = useQuery({
		queryFn: () => Api.get<ApiResponse<UserSearchResponse[]>>(`/api/v1/user/search?email=${emailSearch}`),
		queryKey: ["user search", emailSearch],
		enabled: isValidEmail(emailSearch)
	});

	return (
		<Dialog>
			<DialogTrigger asChild>
				<Button title="new chat" size={"icon"} className="bg-transparent hover:bg-accent"><MessageSquarePlus /></Button>
			</DialogTrigger>
			<DialogContent>
				<DialogHeader>
					<DialogTitle>New Chat</DialogTitle>
					<DialogDescription>Search by user email to add new chat</DialogDescription>
				</DialogHeader>
				<div>
					<div>
						<Input placeholder="Search by user email" value={emailSearch} onChange={(e) => setEmailSearch(e.target.value)} />
					</div>
					<div>
						{
							!isValidEmail(emailSearch) && emailSearch && <p className="text-destructive mt-4 text-center">Please enter a valid email address!</p>
						}
						{
							isLoading && <div className="mt-4 flex justify-center"><Loader className="animate-spin" /></div>
						}
						{
							apiResponse
								? apiResponse.data.map(user => {
									return <FoundUser foundUser={user} key={user.id} />
								})
								: ""
						}
					</div>
				</div>
			</DialogContent>
		</Dialog>
	)
}