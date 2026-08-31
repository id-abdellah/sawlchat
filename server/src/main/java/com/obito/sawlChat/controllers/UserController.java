package com.obito.sawlChat.controllers;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.obito.sawlChat.dto.ApiResponse;
import com.obito.sawlChat.dto.users.MeResponse;
import com.obito.sawlChat.dto.users.UserSearchResponse;
import com.obito.sawlChat.services.UserService;

import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/user")
@RequiredArgsConstructor
public class UserController {
	private final UserService userService;

	@GetMapping("/me")
	public ApiResponse<MeResponse> me() {
		ApiResponse<MeResponse> res = new ApiResponse<>(true, "", userService.me());
		return res;
	}

	@GetMapping("/search")
	public ApiResponse<List<UserSearchResponse>> search(@RequestParam("email") @NotBlank String searchEmail) {
		List<UserSearchResponse> foundUsers = userService.searchUsers(searchEmail);
		return ApiResponse.<List<UserSearchResponse>>builder().success(true).message("").data(foundUsers).build();
	}
}
