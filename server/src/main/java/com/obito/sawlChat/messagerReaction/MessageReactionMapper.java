package com.obito.sawlChat.messagerReaction;

import org.mapstruct.Mapper;

import com.obito.sawlChat.messagerReaction.dto.MessageReactionResponse;
import com.obito.sawlChat.user.UserMapper;

@Mapper(componentModel = "spring", uses = UserMapper.class)
public interface MessageReactionMapper {
	MessageReactionResponse toResponse(MessageReaction messageReaction);
}
