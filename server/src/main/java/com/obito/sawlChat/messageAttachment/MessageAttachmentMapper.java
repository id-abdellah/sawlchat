package com.obito.sawlChat.messageAttachment;

import org.mapstruct.Mapper;

import com.obito.sawlChat.messageAttachment.dto.MessageAttachmentResponse;

@Mapper(componentModel = "spring")
public interface MessageAttachmentMapper {
	MessageAttachmentResponse tResponse(MessageAttachment messageAttachment);
}
