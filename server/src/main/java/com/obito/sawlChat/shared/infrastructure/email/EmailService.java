package com.obito.sawlChat.shared.infrastructure.email;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EmailService {
	private final JavaMailSender mailSender;

	public void sendVerificationOtp(String to, String code) {
		SimpleMailMessage message = new SimpleMailMessage();
		message.setFrom("master.mohamed2018@gmail.com");
		message.setTo(to);
		message.setSubject("Verify your email");
		message.setText("Your verification OTP is: " + code);
		mailSender.send(message);
	}
}
