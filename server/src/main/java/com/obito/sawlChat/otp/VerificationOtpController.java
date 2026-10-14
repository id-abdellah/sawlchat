package com.obito.sawlChat.otp;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.obito.sawlChat.otp.dto.VerifyOtpRequest;
import com.obito.sawlChat.shared.dto.ApiResponse;
import com.obito.sawlChat.shared.security.CurrentUserService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/otp")
@RequiredArgsConstructor
public class VerificationOtpController {

	private final VerificationOtpService verificationOtpService;
	private final CurrentUserService currentUserService;

	@PostMapping("/create")
	public ApiResponse<Void> createNewOtp() {
		verificationOtpService.createOtp(currentUserService.getEmail());
		return new ApiResponse<>(true, "otp was sent to your email", null);
	}

	@PostMapping("/verify")
	public ResponseEntity<ApiResponse<Void>> verifyOtp(@Valid @RequestBody VerifyOtpRequest body) {
		boolean isVerified = verificationOtpService.verifyOtp(body.otp());

		if (!isVerified)
			return ResponseEntity
					.status(HttpStatus.BAD_REQUEST)
					.body(new ApiResponse<Void>(isVerified, "invalid otp", null));

		return ResponseEntity
				.status(HttpStatus.OK)
				.body((new ApiResponse<Void>(isVerified, "otp verified", null)));
	}

}
