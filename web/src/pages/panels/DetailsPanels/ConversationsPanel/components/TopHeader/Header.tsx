import { Button } from "@/shared/components/ui/button";
import { EllipsisVertical } from "lucide-react";
import NewChatDialoge from "./NewChatDialog";


export default function Header() {
	return (
		<div className="flex justify-between items-center">
			<div>
				<h1 className="text-primary text-2xl font-black">Sawl Chat</h1>
			</div>
			<div className="*:bg-transparent *:hover:bg-accent">
				<NewChatDialoge />
				<Button size={"icon"}><EllipsisVertical /></Button>
			</div>
		</div>
	)
}