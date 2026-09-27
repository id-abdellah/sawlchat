package com.obito.sawlChat.message;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.obito.sawlChat.message.dto.MessageResponse;
import com.obito.sawlChat.messageAttachment.MessageAttachmentMapper;
import com.obito.sawlChat.messagerReaction.MessageReactionMapper;
import com.obito.sawlChat.user.UserMapper;

@Mapper(componentModel = "spring", uses = {
		MessageAttachmentMapper.class,
		MessageReactionMapper.class,
		UserMapper.class })
public interface MessageMapper {
	@Mapping(source = "conversation.id", target = "conversationId")
	MessageResponse toResponse(Message message);
}
