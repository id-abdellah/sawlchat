package com.obito.sawlChat.websocket;

import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import com.obito.sawlChat.dto.WsChatMessageDTOs.WsEvent;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class WebSocketService {
	private final SimpMessagingTemplate messagingTemplate;

	public void sendUserNotification(String userEmail, WsEvent<?> notificationEvent) {
		messagingTemplate.convertAndSendToUser(
				userEmail,
				"/queue/notifications",
				notificationEvent);
	}

	public void sendConversationMessage(Long conversationId, WsEvent<?> messageEvent) {
		messagingTemplate.convertAndSend(
				"/topic/conversation/" + conversationId + "/messages",
				messageEvent);
	}
}
