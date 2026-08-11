package com.obito.sawlChat.controllers;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.obito.sawlChat.dto.ApiResponse;
import com.obito.sawlChat.dto.auth.VerifyEmailRequest;
import com.obito.sawlChat.dto.auth.VerifyEmailResponse;
import com.obito.sawlChat.services.UserService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/otp")
@RequiredArgsConstructor
public class OtpController {

	private final UserService userService;

	@PostMapping("/verify")
	public ApiResponse<VerifyEmailResponse> verifyEmail(@Valid @RequestBody VerifyEmailRequest body) {
		VerifyEmailResponse verifyResponse = userService.verifyEmail(body);
		return new ApiResponse<>(true, "", verifyResponse);
	}

}
