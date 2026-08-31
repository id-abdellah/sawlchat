package com.obito.sawlChat.dto;

import lombok.Builder;

@Builder
public record ApiResponse<T>(boolean success, String message, T data) {
}
