import { Button } from "@/shared/components/ui/button";
import { Input } from "@/shared/components/ui/input";
import { Paperclip, FaceSlightlySmilingPlus, SendHorizontal } from "lucide-react";

export default function ChatInput() {
	return <div className="p-2">
		<div className="flex items-center gap-2 bg-sidebar p-2 rounded-md [&_button]:cursor-pointer">
			<Button size={"icon-sm"} className="bg-transparent hover:bg-accent"><Paperclip /></Button>
			<Button size={"icon-sm"} className="bg-transparent hover:bg-accent"><FaceSlightlySmilingPlus /></Button>
			<Input placeholder="type a message ..." className="bg-transparent border-none focus:ring-1!" />
			<Button size={"icon-sm"} className="bg-primary"><SendHorizontal /></Button>
		</div>
		<Input type="file" accept="*" />
	</div>
}
