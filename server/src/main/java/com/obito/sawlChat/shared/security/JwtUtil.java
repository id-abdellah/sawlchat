package com.obito.sawlChat.shared.security;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Component
public class JwtUtil {
	@Value("${jwt.secret}")
	private String jwtSecret;

	private int tokenExpirationDays = 1;

	private SecretKey getKey() {
		return Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
	}

	public String generatedToken(String email) {
		Instant createdAt = Instant.now();
		Instant expiresAt = createdAt.plus(Duration.ofDays(tokenExpirationDays));

		return Jwts.builder()
				.signWith(getKey())
				.subject(email)
				.issuedAt(Date.from(createdAt))
				.expiration(Date.from(expiresAt))
				.compact();
	}

	public String extractUserEmail(String token) {
		String userEmail = Jwts.parser()
				.verifyWith(getKey())
				.build()
				.parseSignedClaims(token)
				.getPayload()
				.getSubject();
		return userEmail;
	}

	public boolean validateToken(String token) {
		try {
			Jwts.parser().verifyWith(getKey()).build().parseSignedClaims(token);
			return true;
		} catch (Exception e) {
			return false;
		}
	}
}
