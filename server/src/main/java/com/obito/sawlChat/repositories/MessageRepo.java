package com.obito.sawlChat.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.obito.sawlChat.models.Message;

@Repository
public interface MessageRepo extends JpaRepository<Message, Long> {

	@Query("""
				SELECT m
				FROM Message m
				LEFT JOIN FETCH m.messageAttachments
				LEFT JOIN FETCH m.sender
				WHERE m.conversation.id = :conversationId
				ORDER BY m.createdAt ASC
			""")
	public List<Message> findMessagesRelatedToConversation(Long conversationId);
}
