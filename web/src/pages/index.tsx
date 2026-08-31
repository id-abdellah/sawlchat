import DetailsPanel from "./panels/DetailsPanels";
import Sidebar from "./panels/Sidebar";
import ChatPanel from "./panels/ChatPanels";

export default function MainPage() {

	return (
		<div className="flex h-dvh">
			<Sidebar className="bg-sidebar border-r p-2 border-r-sidebar-border max-h-full w-16 max-w-16" />
			<DetailsPanel className="bg-sidebar max-h-full p-2 overflow-x-scroll min-w-96 max-w-96 border-r border-muted" />
			<ChatPanel className="w-full min-w-2xl h-dvh max-h-dvh" />
		</div>
	);
}
