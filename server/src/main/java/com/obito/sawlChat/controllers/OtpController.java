package com.obito.sawlChat.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.obito.sawlChat.dto.ApiResponse;
import com.obito.sawlChat.dto.auth.VerifyEmailRequest;
import com.obito.sawlChat.dto.auth.VerifyEmailResponse;
import com.obito.sawlChat.services.CurrentUserService;
import com.obito.sawlChat.services.OtpService;
import com.obito.sawlChat.services.UserService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/otp")
@RequiredArgsConstructor
public class OtpController {

	private final UserService userService;
	private final OtpService otpService;
	private final CurrentUserService currentUserService;

	@PostMapping("/create")
	public ApiResponse<Void> createNewOtp() {
		otpService.createOtp(currentUserService.getEmail());
		return new ApiResponse<>(true, "", null);
	}

	@PostMapping("/verify")
	public ResponseEntity<ApiResponse<VerifyEmailResponse>> verifyEmail(@Valid @RequestBody VerifyEmailRequest body) {
		VerifyEmailResponse verifyResponse = userService.verifyEmail(body);
		return ResponseEntity.status(verifyResponse.isVerified() ? HttpStatus.OK : HttpStatus.BAD_REQUEST)
				.body((new ApiResponse<>(verifyResponse.isVerified(), "", verifyResponse)));
	}

}
