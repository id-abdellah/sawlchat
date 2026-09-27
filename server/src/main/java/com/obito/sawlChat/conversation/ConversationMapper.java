package com.obito.sawlChat.conversation;

import org.mapstruct.Mapper;

import com.obito.sawlChat.conversation.dto.ConversationResponse;
import com.obito.sawlChat.conversationMember.ConversationMemberMapper;

@Mapper(componentModel = "spring", uses = ConversationMemberMapper.class)
public interface ConversationMapper {

	ConversationResponse toResponse(Conversation conversation);

}
