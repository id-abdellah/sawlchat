package com.obito.sawlChat.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.obito.sawlChat.models.EmailVerificationOTP;

@Repository
public interface EmailVerificationOTPRepo extends JpaRepository<EmailVerificationOTP, Long> {
	public EmailVerificationOTP findFirstByUserIdOrderByCreatedAtDesc(Long userId);

	public int deleteByUserId(Long userId);
}
