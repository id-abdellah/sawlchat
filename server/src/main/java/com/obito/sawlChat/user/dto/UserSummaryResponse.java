package com.obito.sawlChat.user.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;

@Builder
public record UserSummaryResponse(
		@NotNull Long id,
		@NotNull String firstName,
		@NotNull String lastName,
		@NotNull String email,
		@NotNull String profileUrl,
		@NotNull String createdAt) {
}
