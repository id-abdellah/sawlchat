package com.obito.sawlChat.dto.users;

import com.obito.sawlChat.enums.UserRole;

import lombok.Builder;

@Builder
public record MeResponse(Long id, String firstName, String lastName, UserRole role, String email, String profileUrl,
		boolean isEmailVerified) {
}
