package com.obito.sawlChat.message.dto;

import java.time.Instant;
import java.util.List;

import com.obito.sawlChat.message.enums.MessageType;
import com.obito.sawlChat.messageAttachment.dto.MessageAttachmentResponse;
import com.obito.sawlChat.messagerReaction.dto.MessageReactionResponse;
import com.obito.sawlChat.user.dto.UserSummaryResponse;

import jakarta.validation.constraints.NotNull;

public record MessageResponse(
		@NotNull Long id,
		@NotNull Long conversationId,
		@NotNull String content,
		@NotNull MessageType type,
		@NotNull Instant createdAt,
		@NotNull Instant lastUpdatedAt,
		@NotNull UserSummaryResponse sender,
		@NotNull List<MessageAttachmentResponse> messageAttachments,
		@NotNull List<MessageReactionResponse> messageReactions) {
}
