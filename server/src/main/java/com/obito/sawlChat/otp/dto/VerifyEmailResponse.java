package com.obito.sawlChat.otp.dto;

import jakarta.validation.constraints.NotNull;

public record VerifyEmailResponse(
		@NotNull boolean isVerified) {
}
