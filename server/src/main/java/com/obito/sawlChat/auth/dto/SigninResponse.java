package com.obito.sawlChat.auth.dto;

import jakarta.validation.constraints.NotNull;

public record SigninResponse(@NotNull String token) {
}
