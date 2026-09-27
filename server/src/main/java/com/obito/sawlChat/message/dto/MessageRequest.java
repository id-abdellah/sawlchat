package com.obito.sawlChat.message.dto;

import com.obito.sawlChat.message.enums.MessageType;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record MessageRequest(
		@NotNull Long conversationId,
		@NotNull @NotBlank String content,
		@NotNull MessageType type) {
}
