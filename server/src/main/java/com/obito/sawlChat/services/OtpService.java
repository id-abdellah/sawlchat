package com.obito.sawlChat.services;

import java.time.Duration;
import java.time.Instant;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.obito.sawlChat.errors.AppError;
import com.obito.sawlChat.models.EmailVerificationOTP;
import com.obito.sawlChat.models.User;
import com.obito.sawlChat.repositories.EmailVerificationOTPRepo;
import com.obito.sawlChat.repositories.UserRepo;
import com.obito.sawlChat.utils.OTPGenerator;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OtpService {
	private final EmailVerificationOTPRepo emailVerificationOTPRepo;
	private final OTPGenerator otpGenerator;
	private final EmailService emailService;
	private final UserRepo userRepo;

	public void createOtp(User user) {
		createOtp(user.getEmail());
	}

	public void createOtp(String email) {

		User user = userRepo.findByEmail(email).orElseThrow(() -> new AppError(HttpStatus.NOT_FOUND, "user not found"));

		String newOtp = otpGenerator.generate();
		Instant expiresAt = Instant.now().plus(Duration.ofMinutes(5));

		EmailVerificationOTP otp = EmailVerificationOTP.builder()
				.otp(newOtp)
				.expiresAt(expiresAt)
				.user(user)
				.build();

		EmailVerificationOTP savedOtp = emailVerificationOTPRepo.save(otp);

		emailService.sendVerificationOtp(user.getEmail(), savedOtp.getOtp());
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
