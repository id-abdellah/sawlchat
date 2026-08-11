package com.obito.sawlChat.services;

import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.obito.sawlChat.dto.auth.SigninRequest;
import com.obito.sawlChat.dto.auth.SigninResponse;
import com.obito.sawlChat.dto.auth.SignupRequest;
import com.obito.sawlChat.dto.auth.VerifyEmailRequest;
import com.obito.sawlChat.dto.auth.VerifyEmailResponse;
import com.obito.sawlChat.enums.UserRole;
import com.obito.sawlChat.errors.AppError;
import com.obito.sawlChat.models.User;
import com.obito.sawlChat.repositories.UserRepo;
import com.obito.sawlChat.utils.JwtUtil;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserService {
	private final UserRepo userRepo;
	private final OtpService otpService;

	private final PasswordEncoder passwordEncoder;
	private final JwtUtil jwtUtil;
	private final AuthenticationManager authenticationManager;

	public void createUser(SignupRequest signupRequest) {

		isUserExists(signupRequest.email());

		final User user = User.builder()
				.firstName(signupRequest.firstName())
				.lastName(signupRequest.lastName())
				.email(signupRequest.email())
				.role(UserRole.ROLE_USER)
				.passwordHash(passwordEncoder.encode(signupRequest.password()))
				.build();

		final User savedUser = userRepo.save(user);

		otpService.createOtp(savedUser);
	}

	public SigninResponse login(SigninRequest signinRequest) {
		Authentication authentication = authenticationManager.authenticate(
				new UsernamePasswordAuthenticationToken(signinRequest.email(), signinRequest.password()));

		final UserDetails userDetails = (UserDetails) authentication.getPrincipal();

		final String token = jwtUtil.generatedToken(userDetails.getUsername());

		return new SigninResponse(token, isEmailVerified(signinRequest.email()));
	}

	@Transactional
	public VerifyEmailResponse verifyEmail(VerifyEmailRequest verifyEmailRequest) {
		User user = userRepo.findByEmail(verifyEmailRequest.email()).orElseThrow();
		boolean isEqual = otpService.verifyOtp(user, verifyEmailRequest.otp());
		if (isEqual) {
			user.setEmailVerified(true);
		}
		return new VerifyEmailResponse(isEqual);
	}

	private void isUserExists(String email) {
		if (userRepo.existsByEmail(email))
			throw new AppError(HttpStatus.CONFLICT, "User already exists!");
	}

	private boolean isEmailVerified(String email) {
		User user = userRepo.findByEmail(email).orElseThrow();
		return user.isEmailVerified();
	}
}
