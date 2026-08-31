package com.obito.sawlChat.controllers;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.obito.sawlChat.services.CurrentUserService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/resource")
@RequiredArgsConstructor
public class MockResource {

	private final CurrentUserService currentUserService;

	@GetMapping
	public String mockResource() {
		return "resource returned. you signed in with " + currentUserService.getEmail();
	}
}
