package com.obito.sawlChat.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.obito.sawlChat.models.MessageAttachment;

@Repository
public interface MessageAttachmentRepo extends JpaRepository<MessageAttachment, Long> {

}
