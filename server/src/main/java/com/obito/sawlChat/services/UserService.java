package com.obito.sawlChat.services;

import java.io.IOException;
import java.util.List;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.obito.sawlChat.dto.auth.SigninRequest;
import com.obito.sawlChat.dto.auth.SigninResponse;
import com.obito.sawlChat.dto.auth.SignupRequest;
import com.obito.sawlChat.dto.auth.VerifyEmailRequest;
import com.obito.sawlChat.dto.auth.VerifyEmailResponse;
import com.obito.sawlChat.dto.users.MeResponse;
import com.obito.sawlChat.dto.users.UserSearchResponse;
import com.obito.sawlChat.enums.FileCategory;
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
	private final CurrentUserService currentUserService;
	private final PasswordEncoder passwordEncoder;
	private final JwtUtil jwtUtil;
	private final AuthenticationManager authenticationManager;
	private final FileStorageService fileStorageService;

	private final int profileImageMaximumSize = 1 * 1024 * 1024; // 1MB

	public void createUser(SignupRequest signupRequest) {

		_isUserExists(signupRequest.email());

		final User user = User.builder()
				.firstName(signupRequest.firstName())
				.lastName(signupRequest.lastName())
				.email(signupRequest.email())
				.role(UserRole.ROLE_USER)
				.emailVerified(true)
				.passwordHash(passwordEncoder.encode(signupRequest.password()))
				.build();

		User savedUser = userRepo.save(user);

		otpService.createOtp(savedUser.getEmail());
	}

	public SigninResponse login(SigninRequest signinRequest) {
		Authentication authentication = authenticationManager.authenticate(
				new UsernamePasswordAuthenticationToken(signinRequest.email(), signinRequest.password()));

		final UserDetails userDetails = (UserDetails) authentication.getPrincipal();

		final String token = jwtUtil.generatedToken(userDetails.getUsername());

		return new SigninResponse(token);
	}

	@Transactional
	public VerifyEmailResponse verifyEmail(VerifyEmailRequest verifyEmailRequest) {
		User user = userRepo.findByEmail(currentUserService.getEmail()).orElseThrow();
		boolean isEqual = otpService.verifyOtp(user, verifyEmailRequest.otp());
		if (isEqual) {
			user.setEmailVerified(true);
		}
		return new VerifyEmailResponse(isEqual);
	}

	public MeResponse me() {
		String userEmail = currentUserService.getEmail();
		User user = userRepo.findByEmail(userEmail).orElseThrow();
		MeResponse userResponse = MeResponse.builder()
				.id(user.getId())
				.firstName(user.getFirstName())
				.lastName(user.getLastName())
				.email(user.getEmail())
				.isEmailVerified(user.isEmailVerified())
				.profileUrl(user.getProfileUrl())
				.role(user.getRole())
				.build();
		return userResponse;
	}

	public List<UserSearchResponse> searchUsers(String searchEmail) {
		List<User> foundUsers = userRepo.findByEmailEqualsIgnoreCase(searchEmail);
		List<UserSearchResponse> toResponseDto = foundUsers.stream().map(
				user -> UserSearchResponse.builder()
						.email(user.getEmail())
						.firstName(user.getFirstName())
						.lastName(user.getLastName())
						.id(user.getId())
						.profileUrl(user.getProfileUrl())
						.build())
				.toList();
		return toResponseDto;
	}

	@Transactional
	public String updateUserProfileImage(MultipartFile file) throws IOException {
		String contentType = file.getContentType();
		if (contentType == null ||
				!Set.of("image/jpeg", "image/png", "image/webp").contains(contentType)) {
			throw new AppError(HttpStatus.BAD_REQUEST, "File type is not supported!");
		}
		if (file.getSize() > profileImageMaximumSize)
			throw new AppError(HttpStatus.BAD_REQUEST, "File is too large!");
		User user = userRepo.findByEmail(currentUserService.getEmail()).orElseThrow();
		String newProfileImgPath = fileStorageService.save(file, FileCategory.PROFILE_IMAGE, user.getId());
		user.setProfileUrl(newProfileImgPath);
		return newProfileImgPath;
	}

	private void _isUserExists(String email) {
		if (userRepo.existsByEmail(email))
			throw new AppError(HttpStatus.CONFLICT, "User already exists!");
	}
}
