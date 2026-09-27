package com.obito.sawlChat.conversation.dto;

import java.time.Instant;
import java.util.List;

import com.obito.sawlChat.conversation.enums.ConversationType;
import com.obito.sawlChat.conversationMember.dto.ConversationMemberResponse;

import jakarta.validation.constraints.NotNull;

public record ConversationResponse(
		@NotNull Long id,
		String name,
		String description,
		String profileUrl,
		@NotNull ConversationType type,
		@NotNull Instant createdAt,
		@NotNull Instant lastUpdatedAt,
		@NotNull List<ConversationMemberResponse> members) {
}