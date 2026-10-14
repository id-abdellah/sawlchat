package com.obito.sawlChat.otp;

import java.time.Instant;

import org.hibernate.annotations.CreationTimestamp;

import com.obito.sawlChat.otp.enums.OtpPurposeEnum;
import com.obito.sawlChat.user.User;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "verification_otps")
@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class VerificationOtp {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private String otp;

	@Enumerated(EnumType.STRING)
	private OtpPurposeEnum purpose;

	@Column(nullable = false)
	private Instant expiresAt;

	@Column(nullable = false)
	@CreationTimestamp
	private Instant createdAt;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "user_id", nullable = false)
	private User user;
}
