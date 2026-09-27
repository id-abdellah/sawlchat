package com.obito.sawlChat.conversationMember;

import org.mapstruct.Mapper;

import com.obito.sawlChat.conversationMember.dto.ConversationMemberResponse;
import com.obito.sawlChat.user.UserMapper;

@Mapper(componentModel = "spring", uses = UserMapper.class)
public interface ConversationMemberMapper {
	ConversationMemberResponse toConversationMemberResponse(ConversationMember conversationMember);
}
