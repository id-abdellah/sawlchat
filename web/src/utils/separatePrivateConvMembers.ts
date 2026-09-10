import type { Conversation, ConversationMember } from "@/dto/ConversationDTOs";
import type { MeResponse } from "@/dto/MeResponse";

export default function separatePrivateConvMembers(choosedChatPanel: Conversation, currentUser: MeResponse) {

	const you: ConversationMember = choosedChatPanel.members.filter(m => m.email == currentUser.email)[0];
	const him: ConversationMember = choosedChatPanel.members.filter(m => m.email != currentUser.email)[0];

	return { you, him }
}