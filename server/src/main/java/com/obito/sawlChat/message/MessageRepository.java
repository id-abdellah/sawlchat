package com.obito.sawlChat.message;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface MessageRepository extends JpaRepository<Message, Long> {

	@Query("""
				SELECT m
				FROM Message m
				JOIN FETCH m.sender
				LEFT JOIN FETCH m.messageAttachments
				WHERE m.conversation.id = :conversationId
				ORDER BY m.createdAt ASC
			""")
	public List<Message> findMessagesRelatedToConversation(Long conversationId);
}
