package com.obito.sawlChat.user.dto;

import com.obito.sawlChat.user.enums.UserRole;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;

@Builder
public record MeResponse(
		@NotNull Long id,
		@NotNull String firstName,
		@NotNull String lastName,
		@NotNull UserRole role,
		@NotNull String email,
		@NotNull String profileUrl,
		@NotNull String createdAt,
		@NotNull boolean isEmailVerified) {
}
