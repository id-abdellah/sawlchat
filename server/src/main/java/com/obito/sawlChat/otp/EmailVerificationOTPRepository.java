package com.obito.sawlChat.otp;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EmailVerificationOTPRepository extends JpaRepository<EmailVerificationOTP, Long> {
	public EmailVerificationOTP findFirstByUserIdOrderByCreatedAtDesc(Long userId);

	public int deleteByUserId(Long userId);
}
