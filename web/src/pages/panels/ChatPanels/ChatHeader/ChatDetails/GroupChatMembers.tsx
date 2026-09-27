import { API_URL } from "@/constants"
import { useUIStore } from "@/store/ui.store"
import { capitalize } from "@/utils/utils"
import AddUserToGroupDialog from "./AddUserToGroupDialog"
import { useAuthStore } from "@/store/auth.store"

export default function GroupChatMembers() {
	const conversation = useUIStore(s => s.choosedChatPanel!)
	const currentUser = useAuthStore(s => s.user!)

	const myGroupRole = () => {
		const me = conversation.members.filter(m => m.user.id == currentUser.id)[0];
		return me.role;
	}

	return (
		<div className="mt-5 space-y-4">
			<div className="flex items-center justify-between">
				<span className="font-medium text-xs text-primary">
					{conversation.members.length} members
				</span>
				{
					(myGroupRole() == "ADMIN" || myGroupRole() == "OWNER") && <AddUserToGroupDialog />
				}
			</div>
			<div className="space-y-3">
				{
					conversation.members.map(member => {
						return (
							<div key={member.user.id} className="flex items-center justify-between select-none hover:bg-accent transition-colors p-2 rounded-md">
								<div className="flex items-center gap-2">
									<img
										className="size-8 rounded-full"
										src={API_URL + member.user.profileUrl}
										alt="" />
									<div>{member.user.firstName} {member.user.lastName}</div>
								</div>
								{
									(member.role == "OWNER" || member.role == "ADMIN")
									&&
									<div className="bg-primary text-black font-medium text-[10px] p-1 rounded-md">
										{"Group " + capitalize(member.role.toLowerCase())}
									</div>
								}
							</div>
						)
					})
				}
			</div>
		</div>
	)
}