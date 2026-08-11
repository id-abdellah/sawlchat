package com.obito.sawlChat.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.obito.sawlChat.models.Message;

@Repository
public interface MessageRepo extends JpaRepository<Message, Long> {

}
