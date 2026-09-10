import { Button } from "@/shared/components/ui/button";
import { DropdownMenu, DropdownMenuContent, DropdownMenuItem, DropdownMenuSeparator, DropdownMenuTrigger } from "@/shared/components/ui/dropdown-menu";
import { authStoreLogout } from "@/store/auth.store";
import { EllipsisVertical, LogOut, Users } from "lucide-react";
import MenuCreateNewGroupDialog from "./MenuCreateNewGroup";
import { useState } from "react";

export default function Menu() {

	const [createGroupDialogOpen, setCreateGroupDialogOpen] = useState<boolean>(false);

	return (
		<DropdownMenu>
			<DropdownMenuTrigger asChild>
				<Button size={"icon"} className="bg-transparent hover:bg-accent"><EllipsisVertical /></Button>
			</DropdownMenuTrigger>
			<DropdownMenuContent>
				<DropdownMenuItem onSelect={() => setCreateGroupDialogOpen(true)}>
					<Users /> New group
				</DropdownMenuItem>
				<DropdownMenuSeparator />
				<DropdownMenuItem className="text-destructive" onClick={() => { authStoreLogout(); location.reload() }}>
					<LogOut /> Log out
				</DropdownMenuItem>
			</DropdownMenuContent>
			<MenuCreateNewGroupDialog open={createGroupDialogOpen} onOpenChange={setCreateGroupDialogOpen} />
		</DropdownMenu>
	)
}