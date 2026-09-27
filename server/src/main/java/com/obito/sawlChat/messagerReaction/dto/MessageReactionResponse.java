package com.obito.sawlChat.messagerReaction.dto;

import com.obito.sawlChat.messagerReaction.enums.MessageReactionType;
import com.obito.sawlChat.user.dto.UserSummaryResponse;

import jakarta.validation.constraints.NotNull;

public record MessageReactionResponse(
		@NotNull Long id,
		@NotNull MessageReactionType reactionType,
		@NotNull UserSummaryResponse user) {

}
