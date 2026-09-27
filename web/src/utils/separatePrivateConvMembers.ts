import type { ConversationMemberResponse, ConversationResponse, MeResponse } from "@/api/generated";

export default function separatePrivateConvMembers(choosedChatPanel: ConversationResponse, currentUser: MeResponse) {

	const you: ConversationMemberResponse = choosedChatPanel.members.filter(m => m.user.email == currentUser.email)[0];
	const him: ConversationMemberResponse = choosedChatPanel.members.filter(m => m.user.email != currentUser.email)[0];

	return { you, him }
}