package com.obito.sawlChat.messageAttachment.dto;

import com.obito.sawlChat.messageAttachment.enums.MessageAttachmentType;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;

@Builder
public record MessageAttachmentResponse(
		@NotNull Long id,
		@NotNull MessageAttachmentType type,
		@NotNull String url) {

}
