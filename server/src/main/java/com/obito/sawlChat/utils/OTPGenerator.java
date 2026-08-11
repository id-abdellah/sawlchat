package com.obito.sawlChat.utils;

import java.security.SecureRandom;

import org.springframework.stereotype.Component;

@Component
public class OTPGenerator {
	private static final SecureRandom RANDOM = new SecureRandom();

	public String generate() {
		return String.format("%06d", RANDOM.nextInt(1_000_000));
	}
}
