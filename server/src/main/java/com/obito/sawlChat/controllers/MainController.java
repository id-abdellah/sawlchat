package com.obito.sawlChat.controllers;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.obito.sawlChat.dto.ApiResponse;

@RestController
@RequestMapping("/api/v1")
@EnableMethodSecurity
public class MainController {

	@GetMapping("/welcome")
	public ApiResponse<String> welcome() {
		return new ApiResponse<String>(true, "welocme brother", "hey man");
	}

	@PreAuthorize("hasRole('USER')")
	@GetMapping("/useronly")
	public String userOnly() {
		return "Only users can access";
	}

	@PreAuthorize("hasRole('ADMIN')")
	@GetMapping("/adminonly")
	public String adminOnly() {
		return "Only admin can access";
	}
}
