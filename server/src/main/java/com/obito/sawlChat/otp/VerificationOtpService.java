package com.obito.sawlChat.otp;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.obito.sawlChat.shared.errors.AppError;
import com.obito.sawlChat.shared.infrastructure.email.EmailService;
import com.obito.sawlChat.shared.security.CurrentUserService;
import com.obito.sawlChat.user.User;
import com.obito.sawlChat.user.UserRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class VerificationOtpService {
	private final VerificationOtpRepository verificationOtpRepository;
	private final CurrentUserService currentUserService;
	private final EmailService emailService;
	private final UserRepository userRepo;

	public void createOtp(String email) {
		User user = userRepo.findByEmail(email).orElseThrow(() -> new AppError(HttpStatus.NOT_FOUND, "user not found"));
		VerificationOtp otp = VerificationOtp.builder()
				.otp(generate())
				.expiresAt(Instant.now().plus(Duration.ofMinutes(5)))
				.user(user)
				.build();
		verificationOtpRepository.save(otp);
		emailService.sendVerificationOtp(user.getEmail(), otp.getOtp());
	}

	@Transactional
	public boolean verifyOtp(String submittedOtp) {
		User user = userRepo.findByEmail(currentUserService.getEmail()).orElseThrow();
		VerificationOtp verificationOtp = verificationOtpRepository
				.findFirstByUserIdOrderByCreatedAtDesc(user.getId())
				.orElseThrow();
		boolean isExpired = isExpired(verificationOtp.getExpiresAt());
		if (isExpired)
			return false;
		boolean isEqual = verificationOtp.getOtp().equals(submittedOtp);
		if (!isEqual)
			return false;
		user.setEmailVerified(true);
		return true;
	}

	@Transactional
	public int deleteOtp(Long userId) {
		return verificationOtpRepository.deleteByUserId(userId);
	}

	private String generate() {
		final SecureRandom RANDOM = new SecureRandom();
		return String.format("%06d", RANDOM.nextInt(1_000_000));
	}

	private boolean isExpired(Instant expiresAt) {
		Instant now = Instant.now();
		return now.isAfter(expiresAt);
	}
}
