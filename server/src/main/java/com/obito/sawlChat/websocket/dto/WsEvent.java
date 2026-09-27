package com.obito.sawlChat.websocket.dto;

import com.obito.sawlChat.websocket.enums.WsEventType;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;

@Builder
public record WsEvent<T>(
		@NotNull WsEventType type,
		T payload) {
}
