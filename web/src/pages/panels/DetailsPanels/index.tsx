import { useUIStore } from "@/store/ui.store"
import ConversationsPanel from "./ConversationsPanel"
import CallsPanel from "./CallsPanel"
import SettingsPanel from "./SettingsPanel"

type Props = {
	className?: string
}

export default function DetailsPanel({ className }: Props) {
	const choosedDetailsPanel = useUIStore(s => s.choosedDetailsPanel)
	return <div className={className}>
		{
			choosedDetailsPanel == "conversations"
				? <ConversationsPanel />
				: choosedDetailsPanel == "calls"
					? <CallsPanel />
					: <SettingsPanel />}
	</div>
}