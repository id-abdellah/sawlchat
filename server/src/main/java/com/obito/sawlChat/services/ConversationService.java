package com.obito.sawlChat.services;

import java.util.List;
import java.util.stream.Stream;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.obito.sawlChat.dto.ConversationDTOs.AddUsersToGroupConversationRequest;
import com.obito.sawlChat.dto.ConversationDTOs.ConversationMemberResponse;
import com.obito.sawlChat.dto.ConversationDTOs.ConversationResponse;
import com.obito.sawlChat.dto.ConversationDTOs.CreateConversationRequest;
import com.obito.sawlChat.dto.WsChatMessageDTOs.WsChatMessageAttachment;
import com.obito.sawlChat.dto.WsChatMessageDTOs.WsChatMessageResponse;
import com.obito.sawlChat.dto.WsChatMessageDTOs.WsEvent;
import com.obito.sawlChat.dto.users.UserSearchResponse;
import com.obito.sawlChat.enums.ConversationMemberRole;
import com.obito.sawlChat.enums.ConversationType;
import com.obito.sawlChat.enums.WsEventType;
import com.obito.sawlChat.errors.AppError;
import com.obito.sawlChat.models.Conversation;
import com.obito.sawlChat.models.ConversationMember;
import com.obito.sawlChat.models.Message;
import com.obito.sawlChat.models.User;
import com.obito.sawlChat.repositories.ConversationMemberRepo;
import com.obito.sawlChat.repositories.ConversationRepo;
import com.obito.sawlChat.repositories.MessageRepo;
import com.obito.sawlChat.repositories.UserRepo;
import com.obito.sawlChat.websocket.WebSocketService;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ConversationService {
	private final ConversationRepo conversationRepo;
	private final ConversationMemberRepo conversationMemberRepo;
	private final CurrentUserService currentUserService;
	private final WebSocketService webSocketService;
	private final UserRepo userRepo;
	private final MessageRepo messageRepo;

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
		User user = userRepo.findByEmail(currentUserService.getEmail()).orElseThrow();
		return conversationRepo.findUserConversations(user.getId())
				.stream()
				.map(c -> ConversationResponse
						.builder()
						.id(c.getId())
						.name(c.getName())
						.description(c.getDescription())
						.profileUrl(c.getProfileUrl())
						.type(c.getType())
						.createdAt(c.getCreatedAt())
						.lastUpdatedAt(c.getLastUpdatedAt())
						.members(c
								.getMembers()
								.stream()
								.map(cm -> ConversationMemberResponse.builder()
										.id(cm.getUser().getId())
										.email(cm.getUser().getEmail())
										.firstName(cm.getUser().getFirstName())
										.lastName(cm.getUser().getLastName())
										.profileUrl(cm.getUser().getProfileUrl())
										.role(cm.getRole())
										.build())
								.toList())
						.build())
				.toList();
	}

	public List<WsChatMessageResponse> getConversationMessages(Long conversationId) {
		boolean isMember = conversationMemberRepo.existsByConversationIdAndUserEmail(conversationId,
				currentUserService.getEmail());
		if (!isMember)
			throw new AppError(HttpStatus.FORBIDDEN, "Forbidden");
		List<Message> messages = messageRepo.findMessagesRelatedToConversation(conversationId);
		List<WsChatMessageResponse> wsChatMessageResponse = messages
				.stream()
				.map(msg -> WsChatMessageResponse
						.builder()
						.id(msg.getId())
						.sender(UserSearchResponse
								.builder()
								.id(msg.getSender().getId())
								.email(msg.getSender().getEmail())
								.firstName(msg.getSender().getFirstName())
								.lastName(msg.getSender().getLastName())
								.profileUrl(msg.getSender().getProfileUrl())
								.build())
						.conversationId(conversationId)
						.content(msg.getContent())
						.type(msg.getType())
						.createdAt(msg.getCreatedAt())
						.lastUpdatedAt(msg.getLastUpdatedAt())
						.isEdited(msg.isEdited())
						.attachments(msg.getMessageAttachments().stream()
								.map(att -> WsChatMessageAttachment.builder()
										.id(att.getId())
										.url(att.getUrl())
										.type(att.getType())
										.build())
								.toList())
						.build())
				.toList();
		return wsChatMessageResponse;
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
