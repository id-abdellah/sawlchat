package com.obito.sawlChat.services;

import java.util.List;

import org.springframework.stereotype.Service;

import com.obito.sawlChat.dto.ConversationDTOs.AddPrivateConversationRequest;
import com.obito.sawlChat.dto.ConversationDTOs.ConversationMemberResponse;
import com.obito.sawlChat.dto.ConversationDTOs.ConversationResponse;
import com.obito.sawlChat.enums.ConversationMemberRole;
import com.obito.sawlChat.enums.ConversationType;
import com.obito.sawlChat.models.Conversation;
import com.obito.sawlChat.models.ConversationMember;
import com.obito.sawlChat.models.User;
import com.obito.sawlChat.repositories.ConversationMemberRepo;
import com.obito.sawlChat.repositories.ConversationRepo;
import com.obito.sawlChat.repositories.UserRepo;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ConversationService {
	private final ConversationRepo conversationRepo;
	private final ConversationMemberRepo conversationMemberRepo;
	private final CurrentUserService currentUserService;
	private final UserRepo userRepo;

	@Transactional
	public void addPrivateConversation(AddPrivateConversationRequest body) {

		User user1 = userRepo.findByEmail(currentUserService.getEmail()).orElseThrow();
		User user2 = userRepo.findByEmail(body.with()).orElseThrow();

		Conversation conversation = Conversation.builder()
				.type(ConversationType.PRIVATE)
				.build();

		conversationRepo.save(conversation);

		ConversationMember member1 = ConversationMember.builder()
				.conversation(conversation)
				.user(user1)
				.role(ConversationMemberRole.MEMEBER)
				.build();

		ConversationMember member2 = ConversationMember.builder()
				.conversation(conversation)
				.user(user2)
				.role(ConversationMemberRole.MEMEBER)
				.build();

		conversationMemberRepo.saveAll(List.of(member1, member2));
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
										.userId(cm.getUser().getId())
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
}
