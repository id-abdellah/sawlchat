package com.obito.sawlChat.conversation;

import java.util.List;
import java.util.stream.Stream;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.obito.sawlChat.conversation.dto.AddUsersToGroupConversationRequest;
import com.obito.sawlChat.conversation.dto.ConversationResponse;
import com.obito.sawlChat.conversation.dto.CreateConversationRequest;
import com.obito.sawlChat.conversation.enums.ConversationType;
import com.obito.sawlChat.conversationMember.ConversationMember;
import com.obito.sawlChat.conversationMember.ConversationMemberRepository;
import com.obito.sawlChat.conversationMember.enums.ConversationMemberRole;
import com.obito.sawlChat.message.Message;
import com.obito.sawlChat.message.MessageMapper;
import com.obito.sawlChat.message.MessageRepository;
import com.obito.sawlChat.message.dto.MessageResponse;
import com.obito.sawlChat.shared.errors.AppError;
import com.obito.sawlChat.shared.security.CurrentUserService;
import com.obito.sawlChat.user.User;
import com.obito.sawlChat.user.UserRepository;
import com.obito.sawlChat.websocket.WebSocketService;
import com.obito.sawlChat.websocket.dto.WsEvent;
import com.obito.sawlChat.websocket.enums.WsEventType;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ConversationService {
	private final ConversationRepository conversationRepo;
	private final ConversationMemberRepository conversationMemberRepo;
	private final CurrentUserService currentUserService;
	private final WebSocketService webSocketService;
	private final UserRepository userRepo;
	private final MessageRepository messageRepo;
	private final ConversationMapper conversationMapper;
	private final MessageMapper messageMapper;

	@Transactional
	public void createConversation(CreateConversationRequest body) {
		User creator = userRepo.findByEmail(currentUserService.getEmail()).orElseThrow();
		List<User> withUsers = userRepo.findByIdIn(body.usersId());
		if (withUsers.isEmpty() && body.type() == ConversationType.PRIVATE)
			throw new AppError(HttpStatus.BAD_REQUEST, "No user found to create conversation with!");

		Conversation conversation = Conversation.builder()
				.name(body.name())
				.description(body.description())
				.type(body.type())
				.profileUrl(body.type() == ConversationType.GROUP ? "/uploads/profiles/group-default.png" : null)
				.build();

		Conversation savedConversation = conversationRepo.save(conversation);

		List<ConversationMember> members = Stream
				.concat(Stream.of(creator), withUsers.stream())
				.map(user -> ConversationMember
						.builder()
						.conversation(savedConversation)
						.user(user)
						.role(
								user.getId().equals(creator.getId())
										&& conversation.getType() == ConversationType.GROUP
												? ConversationMemberRole.OWNER
												: ConversationMemberRole.MEMBER)
						.build())
				.toList();

		conversationMemberRepo.saveAll(members);

		withUsers.stream().forEach(user -> webSocketService
				.sendUserNotification(
						user.getEmail(),
						new WsEvent<Void>(WsEventType.NOTIFICATION_CONVERSATION_ADDED, null)));
	}

	public List<ConversationResponse> getUserConversations() {
		User currentUser = userRepo.findByEmail(currentUserService.getEmail()).orElseThrow();

		List<Conversation> userConversations = conversationRepo.findUserConversations(currentUser.getId());

		List<ConversationResponse> toResponse = userConversations
				.stream()
				.map(conversation -> conversationMapper.toResponse(conversation))
				.toList();

		return toResponse;
	}

	public List<MessageResponse> getConversationMessages(Long conversationId) {

		boolean isMember = conversationMemberRepo.existsByConversationIdAndUserEmail(conversationId,
				currentUserService.getEmail());
		if (!isMember)
			throw new AppError(HttpStatus.FORBIDDEN, "Forbidden");

		List<Message> messages = messageRepo.findMessagesRelatedToConversation(conversationId);

		List<MessageResponse> messagesResponse = messages.stream()
				.map(msg -> messageMapper.toResponse(msg))
				.toList();

		return messagesResponse;
	}

	@Transactional
	public void addUsersToGroupConversation(AddUsersToGroupConversationRequest body) {
		List<User> usersToAdd = userRepo.findByIdIn(body.idList());
		Conversation groupConversation = conversationRepo.findById(body.conversationId()).orElseThrow();
		if (groupConversation.getType() != ConversationType.GROUP)
			throw new AppError(HttpStatus.BAD_REQUEST, "conversation is not a group");

		List<ConversationMember> conversationMembers = usersToAdd.stream()
				.map(user -> {
					ConversationMember member = ConversationMember.builder()
							.user(user)
							.conversation(groupConversation)
							.role(ConversationMemberRole.MEMBER)
							.build();
					return member;
				}).toList();

		conversationMemberRepo.saveAll(conversationMembers);

		usersToAdd.forEach(user -> {
			webSocketService.sendUserNotification(
					user.getEmail(),
					WsEvent.<Void>builder()
							.type(WsEventType.NOTIFICATION_CONVERSATION_ADDED)
							.payload(null).build());
		});
	}

}
