package com.obito.sawlChat.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record VerifyEmailRequest(@NotBlank @Size(min = 6, max = 6) String otp, @Email @NotBlank String email) {
}
