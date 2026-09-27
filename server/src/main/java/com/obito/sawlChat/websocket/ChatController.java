package com.obito.sawlChat.websocket;

import java.security.Principal;

import org.springframework.http.HttpStatus;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.stereotype.Controller;

import com.obito.sawlChat.conversation.Conversation;
import com.obito.sawlChat.conversation.ConversationRepository;
import com.obito.sawlChat.conversationMember.ConversationMember;
import com.obito.sawlChat.conversationMember.ConversationMemberRepository;
import com.obito.sawlChat.message.Message;
import com.obito.sawlChat.message.MessageMapper;
import com.obito.sawlChat.message.MessageRepository;
import com.obito.sawlChat.message.dto.MessageRequest;
import com.obito.sawlChat.message.dto.MessageResponse;
import com.obito.sawlChat.shared.errors.AppError;
import com.obito.sawlChat.user.User;
import com.obito.sawlChat.user.UserRepository;
import com.obito.sawlChat.websocket.dto.WsEvent;
import com.obito.sawlChat.websocket.enums.WsEventType;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class ChatController {
	private final UserRepository userRepo;
	private final ConversationRepository conversationRepo;
	private final ConversationMemberRepository conversationMemberRepo;
	private final MessageRepository messageRepo;
	private final MessageMapper messageMapper;
	private final WebSocketService webSocketService;

	@Transactional
	@MessageMapping("/chat")
	public void sendMessage(MessageRequest msgReq, Principal principal) {

		User sender = userRepo.findByEmail(principal.getName()).orElseThrow();
		Conversation conversation = conversationRepo.findById(msgReq.conversationId()).orElseThrow();

		boolean isMember = conversationMemberRepo.existsByConversationIdAndUserEmail(conversation.getId(),
				sender.getEmail());

		if (!isMember)
			throw new AppError(HttpStatus.FORBIDDEN, "not a member!");

		Message message = Message
				.builder()
				.content(msgReq.content())
				.type(msgReq.type())
				.sender(sender)
				.conversation(conversation)
				.build();

		Message savedMessage = messageRepo.save(message);

		MessageResponse messageResponse = messageMapper.toResponse(savedMessage);

		webSocketService.sendConversationMessage(
				conversation.getId(),
				new WsEvent<MessageResponse>(WsEventType.MESSAGE, messageResponse));

		for (ConversationMember member : conversation.getMembers()) {
			User user = member.getUser();
			webSocketService.sendUserNotification(
					user.getEmail(),
					new WsEvent<MessageResponse>(WsEventType.NOTIFICATION_MESSAGE_ARRIVED, messageResponse));
		}
	}
}