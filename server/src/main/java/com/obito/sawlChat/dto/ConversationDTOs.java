package com.obito.sawlChat.dto;

import java.time.Instant;
import java.util.List;

import com.obito.sawlChat.enums.ConversationMemberRole;
import com.obito.sawlChat.enums.ConversationType;

import jakarta.annotation.Nullable;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Builder;

public class ConversationDTOs {

	public record CreateConversation(
			ConversationType type,
			List<Long> membersId,
			@NotBlank @Size(min = 3) String name,
			@Nullable @Size(max = 255) String description) {
	}

	public record AddPrivateConversationRequest(@NotBlank @Email String with) {
	}

	public record CreateGroupConversationRequest(
			@NotBlank @Size(min = 3) String name,
			@Nullable @Size(max = 255) String description) {
	}

	public record AddUsersToGroupConversationRequest(
			@NotEmpty List<Long> idList,
			@NotNull Long conversationId) {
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
			Long id,
			String email,
			String firstName,
			String lastName,
			String profileUrl,
			ConversationMemberRole role) {
	}
}
