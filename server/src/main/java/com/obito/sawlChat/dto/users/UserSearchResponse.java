package com.obito.sawlChat.dto.users;

import lombok.Builder;

@Builder
public record UserSearchResponse(
		Long id,
		String profileUrl,
		String email,
		String firstName,
		String lastName) {
}
