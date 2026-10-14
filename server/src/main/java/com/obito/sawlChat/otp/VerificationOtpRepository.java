package com.obito.sawlChat.otp;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface VerificationOtpRepository extends JpaRepository<VerificationOtp, Long> {
	public Optional<VerificationOtp> findFirstByUserIdOrderByCreatedAtDesc(Long userId);

	public int deleteByUserId(Long userId);
}
