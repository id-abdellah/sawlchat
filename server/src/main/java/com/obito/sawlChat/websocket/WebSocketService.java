package com.obito.sawlChat.websocket;

import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import com.obito.sawlChat.websocket.dto.WsEvent;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class WebSocketService {
	private final SimpMessagingTemplate messagingTemplate;

	public void sendUserNotification(String userEmail, WsEvent<?> eventMsg) {
		messagingTemplate.convertAndSendToUser(
				userEmail,
				"/queue/notifications",
				eventMsg);
	}

	public void sendConversationMessage(Long conversationId, WsEvent<?> eventMsg) {
		messagingTemplate.convertAndSend(
				"/topic/conversation/" + conversationId + "/messages",
				eventMsg);
	}
}
