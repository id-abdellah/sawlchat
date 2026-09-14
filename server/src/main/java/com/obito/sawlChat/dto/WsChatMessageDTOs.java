package com.obito.sawlChat.dto;

import java.time.Instant;
import java.util.List;

import com.obito.sawlChat.dto.users.UserSearchResponse;
import com.obito.sawlChat.enums.MessageAttachmentType;
import com.obito.sawlChat.enums.MessageType;
import com.obito.sawlChat.enums.WsEventType;

import lombok.Builder;

public class WsChatMessageDTOs {

	@Builder
	public record WsChatMessageAttachment(
			Long id,
			String url,
			MessageAttachmentType type) {
	}

	public record WsChatMessageRequest(
			UserSearchResponse sender,
			UserSearchResponse receiver,
			Long conversationId,
			String content,
			MessageType type,
			List<WsChatMessageAttachment> attachments) {
	}

	@Builder
	public record WsChatMessageResponse(
			UserSearchResponse sender,
			UserSearchResponse receiver,
			Long conversationId,
			String content,
			MessageType type,
			List<WsChatMessageAttachment> attachments,

			Long id,
			boolean isEdited,
			Instant createdAt,
			Instant lastUpdatedAt) {
	}

	@Builder
	public record WsEvent<T>(
			WsEventType type,
			T payload) {
	}
}
