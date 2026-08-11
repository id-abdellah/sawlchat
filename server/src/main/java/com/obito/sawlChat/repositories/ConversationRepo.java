package com.obito.sawlChat.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.obito.sawlChat.models.Conversation;

@Repository
public interface ConversationRepo extends JpaRepository<Conversation, Long> {

}
