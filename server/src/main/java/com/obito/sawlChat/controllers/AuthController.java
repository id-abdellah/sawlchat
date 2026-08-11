package com.obito.sawlChat.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.obito.sawlChat.dto.ApiResponse;
import com.obito.sawlChat.dto.auth.SigninRequest;
import com.obito.sawlChat.dto.auth.SigninResponse;
import com.obito.sawlChat.dto.auth.SignupRequest;
import com.obito.sawlChat.services.UserService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

	private final UserService userService;

	@PostMapping("/signup")
	public ResponseEntity<ApiResponse<Void>> signup(@Valid @RequestBody SignupRequest body) {
		userService.createUser(body);
		ApiResponse<Void> res = new ApiResponse<>(true, "User created!", null);
		return ResponseEntity.status(HttpStatus.CREATED).body(res);
	}

	@PostMapping("/signin")
	public ApiResponse<SigninResponse> signin(@Valid @RequestBody SigninRequest body) {
		SigninResponse signinResponse = userService.login(body);
		return new ApiResponse<>(true, "", signinResponse);
	}

}
