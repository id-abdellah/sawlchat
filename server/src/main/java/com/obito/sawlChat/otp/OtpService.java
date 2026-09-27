package com.obito.sawlChat.otp;

import java.time.Duration;
import java.time.Instant;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.obito.sawlChat.shared.errors.AppError;
import com.obito.sawlChat.user.User;
import com.obito.sawlChat.user.UserRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OtpService {
	private final EmailVerificationOTPRepository emailVerificationOTPRepo;
	private final OTPGenerator otpGenerator;
	// private final EmailService emailService;
	private final UserRepository userRepo;

	public void createOtp(String email) {

		User user = userRepo.findByEmail(email).orElseThrow(() -> new AppError(HttpStatus.NOT_FOUND, "user not found"));

		String newOtp = otpGenerator.generate();
		Instant expiresAt = Instant.now().plus(Duration.ofMinutes(5));

		EmailVerificationOTP otp = EmailVerificationOTP.builder()
				.otp(newOtp)
				.expiresAt(expiresAt)
				.user(user)
				.build();

		// EmailVerificationOTP savedOtp = emailVerificationOTPRepo.save(otp);
		emailVerificationOTPRepo.save(otp);

		// emailService.sendVerificationOtp(user.getEmail(), savedOtp.getOtp());
	}

	public boolean verifyOtp(User user, String otp) {
		EmailVerificationOTP dbOtp = emailVerificationOTPRepo.findFirstByUserIdOrderByCreatedAtDesc(user.getId());
		return otp.equals(dbOtp.getOtp());
	}

	@Transactional
	public int deleteOtp(Long userId) {
		return emailVerificationOTPRepo.deleteByUserId(userId);
	}
}
