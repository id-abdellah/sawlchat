package com.obito.sawlChat.services;

import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.obito.sawlChat.dto.auth.SigninRequest;
import com.obito.sawlChat.dto.auth.SignupRequest;
import com.obito.sawlChat.enums.UserRole;
import com.obito.sawlChat.errors.AppError;
import com.obito.sawlChat.models.User;
import com.obito.sawlChat.repositories.UserRepo;
import com.obito.sawlChat.utils.JwtUtil;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserService {
	private final UserRepo userRepo;
	private final PasswordEncoder passwordEncoder;
	private final JwtUtil jwtUtil;
	private final AuthenticationManager authenticationManager;

	public void createUser(SignupRequest signupRequest) {
		if (userRepo.existsByEmail(signupRequest.email()))
			throw new AppError(HttpStatus.CONFLICT, "User already exists!");

		final User user = User.builder()
				.firstName(signupRequest.firstName())
				.lastName(signupRequest.lastName())
				.email(signupRequest.email())
				.role(UserRole.ROLE_USER)
				.passwordHash(passwordEncoder.encode(signupRequest.password()))
				.build();

		userRepo.save(user);
	}

	public String login(SigninRequest signinRequest) {
		Authentication authentication = authenticationManager.authenticate(
				new UsernamePasswordAuthenticationToken(signinRequest.email(), signinRequest.password()));

		final UserDetails userDetails = (UserDetails) authentication.getPrincipal();

		return jwtUtil.generatedToken(userDetails.getUsername());
	}
}
