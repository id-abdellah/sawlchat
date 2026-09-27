package com.obito.sawlChat.conversation.dto;

import java.util.List;

import com.obito.sawlChat.conversation.enums.ConversationType;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateConversationRequest(
		@NotNull ConversationType type,
		@NotNull List<Long> usersId,
		@Size(min = 3) String name,
		@Size(max = 255) String description) {

}
