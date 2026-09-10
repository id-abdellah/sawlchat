import { Button } from "@/shared/components/ui/button";
import { Popover, PopoverContent, PopoverTrigger } from "@/shared/components/ui/popover";
import { Theme } from "emoji-picker-react";
import { FaceSlightlySmilingPlus, Loader } from "lucide-react";
import { lazy, Suspense } from "react";

type Props = {
	handleEmojiClick: (emoji: string) => void
}

const LazyEmojiPicker = lazy(() => import("emoji-picker-react"));

export default function EmojiPicker({ handleEmojiClick }: Props) {
	return (
		<Popover>
			<PopoverTrigger asChild>
				<Button size={"icon-sm"} className="bg-transparent hover:bg-accent"><FaceSlightlySmilingPlus /></Button>
			</PopoverTrigger>
			<PopoverContent className="w-fit">
				<Suspense fallback={<Loader className="animate-spin" />}>
					<LazyEmojiPicker theme={Theme.DARK} onEmojiClick={(emoji) => handleEmojiClick(emoji.emoji)} />
				</Suspense>
			</PopoverContent>
		</Popover>
	)
}