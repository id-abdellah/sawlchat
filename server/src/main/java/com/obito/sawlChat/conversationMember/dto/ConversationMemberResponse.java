package com.obito.sawlChat.conversationMember.dto;

import com.obito.sawlChat.conversationMember.enums.ConversationMemberRole;
import com.obito.sawlChat.user.dto.UserSummaryResponse;

import jakarta.validation.constraints.NotNull;

public record ConversationMemberResponse(
		@NotNull UserSummaryResponse user,
		@NotNull ConversationMemberRole role) {

}
