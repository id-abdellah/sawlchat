package com.obito.sawlChat.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.obito.sawlChat.models.MessageReaction;

@Repository
public interface MessageReactionRepo extends JpaRepository<MessageReaction, Long> {

}
