package com.obito.sawlChat.user;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.obito.sawlChat.user.dto.MeResponse;
import com.obito.sawlChat.user.dto.UserSummaryResponse;

@Mapper(componentModel = "spring")
public interface UserMapper {

	@Mapping(source = "emailVerified", target = "isEmailVerified")
	MeResponse toMeResponse(User user);

	UserSummaryResponse toUserSearchResponse(User user);
}
