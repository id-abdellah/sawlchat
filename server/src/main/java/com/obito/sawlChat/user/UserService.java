package com.obito.sawlChat.user;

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

import com.obito.sawlChat.auth.dto.SigninRequest;
import com.obito.sawlChat.auth.dto.SigninResponse;
import com.obito.sawlChat.auth.dto.SignupRequest;
import com.obito.sawlChat.otp.OtpService;
import com.obito.sawlChat.otp.dto.VerifyEmailRequest;
import com.obito.sawlChat.otp.dto.VerifyEmailResponse;
import com.obito.sawlChat.shared.errors.AppError;
import com.obito.sawlChat.shared.infrastructure.storage.FileCategoryEnum;
import com.obito.sawlChat.shared.infrastructure.storage.FileStorageService;
import com.obito.sawlChat.shared.security.CurrentUserService;
import com.obito.sawlChat.shared.security.JwtUtil;
import com.obito.sawlChat.user.dto.MeResponse;
import com.obito.sawlChat.user.dto.UserSummaryResponse;
import com.obito.sawlChat.user.enums.UserRole;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserService {
	private final UserRepository userRepo;
	private final OtpService otpService;
	private final CurrentUserService currentUserService;
	private final PasswordEncoder passwordEncoder;
	private final JwtUtil jwtUtil;
	private final AuthenticationManager authenticationManager;
	private final UserMapper userMapper;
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
		MeResponse userResponse = userMapper.toMeResponse(user);
		return userResponse;
	}

	public List<UserSummaryResponse> searchUsers(String searchEmail) {
		List<User> foundUsers = userRepo.findByEmailEqualsIgnoreCase(searchEmail);
		List<UserSummaryResponse> toResponseDto = foundUsers.stream().map(
				user -> userMapper.toUserSearchResponse(user))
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
		String newProfileImgPath = fileStorageService.save(file, FileCategoryEnum.PROFILE_IMAGE, user.getId());
		user.setProfileUrl(newProfileImgPath);
		return newProfileImgPath;
	}

	private void _isUserExists(String email) {
		if (userRepo.existsByEmail(email))
			throw new AppError(HttpStatus.CONFLICT, "User already exists!");
	}
}
