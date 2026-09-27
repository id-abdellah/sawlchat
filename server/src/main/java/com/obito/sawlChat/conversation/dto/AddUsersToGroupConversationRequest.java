package com.obito.sawlChat.conversation.dto;

import java.util.List;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public record AddUsersToGroupConversationRequest(
		@NotEmpty List<Long> idList,
		@NotNull Long conversationId) {

}
