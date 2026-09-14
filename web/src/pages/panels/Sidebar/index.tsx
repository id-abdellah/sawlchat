import { API_URL } from "@/constants"
import { Button } from "@/shared/components/ui/button"
import { useAuthStore } from "@/store/auth.store"
import { uiStoreSetDetailPanel, useUIStore } from "@/store/ui.store"
import { fullName } from "@/utils/utils"
import { MessageSquareText, Phone } from "lucide-react"


type Props = {
	className?: string
}

export default function Sidebar({ className }: Props) {

	const user = useAuthStore(s => s.user!)
	const choosedDetailsPanel = useUIStore(s => s.choosedDetailsPanel)

	return <div className={className}>
		<div className="flex flex-col justify-between h-full">
			<div className="space-y-2">
				<div>
					<Button
						onClick={() => uiStoreSetDetailPanel("conversations")}
						data-ischoosed={choosedDetailsPanel == "conversations"}
						className="bg-transparent cursor-pointer hover:bg-sidebar-accent active:scale-95 data-[ischoosed=true]:bg-sidebar-accent">
						<MessageSquareText />
					</Button>
				</div>
				<div>
					<Button
						onClick={() => uiStoreSetDetailPanel("calls")}
						data-ischoosed={choosedDetailsPanel == "calls"}
						className="bg-transparent cursor-pointer hover:bg-sidebar-accent active:scale-95 data-[ischoosed=true]:bg-sidebar-accent">
						<Phone />
					</Button>
				</div>
			</div>
			<div title={fullName(user.firstName, user.lastName)}>
				<Button
					onClick={() => uiStoreSetDetailPanel("settings")}
					data-ischoosed={choosedDetailsPanel == "settings"}
					className="bg-transparent p-1 hover:bg-sidebar-accent cursor-pointer data-[ischoosed=true]:bg-sidebar-accent">
					<img className="rounded-md" src={API_URL + user.profileUrl} />
				</Button>
			</div>
		</div>
	</div>
}