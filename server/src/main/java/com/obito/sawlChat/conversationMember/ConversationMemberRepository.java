package com.obito.sawlChat.conversationMember;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ConversationMemberRepository extends JpaRepository<ConversationMember, Long> {

	public List<ConversationMember> findAllByUserId(Long userId);

	public boolean existsByConversationIdAndUserEmail(Long conversationId, String userEmail);
}
