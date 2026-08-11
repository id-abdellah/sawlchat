package com.obito.sawlChat.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SignupRequest(
		@NotBlank @Size(min = 4, max = 20) String firstName,
		@NotBlank @Size(min = 4, max = 20) String lastName,
		@Email @NotBlank String email,
		@NotBlank @Size(min = 8, message = "password should be at leas 8 characters long") String password) {
}