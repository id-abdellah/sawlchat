import NewChatDialoge from "./NewChatDialog";
import Menu from "./Menu";


export default function Header() {
	return (
		<div className="flex justify-between items-center">
			<div>
				<h1 className="text-primary text-2xl font-black">Sawl Chat</h1>
			</div>
			<div>
				<NewChatDialoge />
				<Menu />
			</div>
		</div>
	)
}