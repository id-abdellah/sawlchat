package com.obito.sawlChat.websocket;

import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.stereotype.Controller;

import com.obito.sawlChat.dto.WsChatMessageDTOs;
import com.obito.sawlChat.dto.WsChatMessageDTOs.WsChatMessageRequest;
import com.obito.sawlChat.dto.WsChatMessageDTOs.WsChatMessageResponse;
import com.obito.sawlChat.dto.WsChatMessageDTOs.WsEvent;
import com.obito.sawlChat.enums.WsEventType;
import com.obito.sawlChat.models.Conversation;
import com.obito.sawlChat.models.Message;
import com.obito.sawlChat.models.User;
import com.obito.sawlChat.repositories.ConversationRepo;
import com.obito.sawlChat.repositories.MessageRepo;
import com.obito.sawlChat.repositories.UserRepo;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class ChatController {
	private final UserRepo userRepo;
	private final ConversationRepo conversationRepo;
	private final MessageRepo messageRepo;
	private final WebSocketService webSocketService;

	@MessageMapping("/chat")
	public void sendMessage(WsChatMessageRequest messageRequest) {

		User sender = userRepo.findByEmail(messageRequest.sender().email()).orElseThrow();
		Conversation conversation = conversationRepo.findById(messageRequest.conversationId()).orElseThrow();

		Message message = Message
				.builder()
				.content(messageRequest.content())
				.type(messageRequest.type())
				.sender(sender)
				.conversation(conversation)
				.build();

		Message savedMessage = messageRepo.save(message);

		WsChatMessageDTOs.WsChatMessageResponse messageResponse = WsChatMessageResponse
				.builder()
				.id(savedMessage.getId())
				.sender(messageRequest.sender())
				.receiver(messageRequest.receiver())
				.conversationId(conversation.getId())
				.content(savedMessage.getContent())
				.type(savedMessage.getType())
				.createdAt(savedMessage.getCreatedAt())
				.lastUpdatedAt(savedMessage.getLastUpdatedAt())
				.isEdited(savedMessage.isEdited())
				.build();

		webSocketService.sendConversationMessage(
				messageRequest.conversationId(),
				WsEvent
						.<WsChatMessageResponse>builder()
						.type(WsEventType.MESSAGE)
						.payload(messageResponse)
						.build());

		webSocketService.sendUserNotification(
				messageRequest.receiver().email(),
				WsEvent
						.<WsChatMessageResponse>builder()
						.type(WsEventType.NOTIFICATION_MESSAGE_ARRIVED)
						.payload(messageResponse)
						.build());

		// messagingTemplate.convertAndSend(
		// "/topic/conversation/" + messageRequest.conversationId() + "/messages",
		// WsEvent
		// .<WsChatMessageResponse>builder()
		// .type(WsEventType.MESSAGE)
		// .payload(messageResponse)
		// .build());

		// messagingTemplate.convertAndSendToUser(
		// messageRequest.receiver().email(),
		// "/queue/notifications",
		// WsEvent
		// .<WsChatMessageResponse>builder()
		// .type(WsEventType.NOTIFICATION_MESSAGE_ARRIVED)
		// .payload(messageResponse)
		// .build());
	}
}