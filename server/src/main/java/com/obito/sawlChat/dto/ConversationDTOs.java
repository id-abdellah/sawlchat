package com.obito.sawlChat.dto;

import java.time.Instant;
import java.util.List;

import com.obito.sawlChat.enums.ConversationMemberRole;
import com.obito.sawlChat.enums.ConversationType;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Builder;

public class ConversationDTOs {

	public record AddPrivateConversationRequest(@NotBlank @Email String with) {
	}

	@Builder
	public record ConversationResponse(
			Long id,
			String name,
			String description,
			String profileUrl,
			ConversationType type,
			Instant createdAt,
			Instant lastUpdatedAt,
			List<ConversationMemberResponse> members) {
	}

	@Builder
	public record ConversationMemberResponse(
			Long userId,
			String email,
			String firstName,
			String lastName,
			String profileUrl,
			ConversationMemberRole role) {
	}
}
