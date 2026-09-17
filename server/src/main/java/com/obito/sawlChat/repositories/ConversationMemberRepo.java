package com.obito.sawlChat.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.obito.sawlChat.models.ConversationMember;

@Repository
public interface ConversationMemberRepo extends JpaRepository<ConversationMember, Long> {

	public List<ConversationMember> findAllByUserId(Long userId);

	public boolean existsByConversationIdAndUserEmail(Long conversationId, String userEmail);
}
