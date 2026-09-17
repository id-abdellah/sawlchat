package com.obito.sawlChat.controllers;

import java.io.IOException;
import java.util.List;

import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.obito.sawlChat.dto.ApiResponse;
import com.obito.sawlChat.dto.users.MeResponse;
import com.obito.sawlChat.dto.users.UserSearchResponse;
import com.obito.sawlChat.services.UserService;

import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/user")
@RequiredArgsConstructor
@EnableMethodSecurity
public class UserController {
	private final UserService userService;

	@GetMapping("/search")
	public ApiResponse<List<UserSearchResponse>> search(@RequestParam("email") @NotBlank String searchEmail) {
		List<UserSearchResponse> foundUsers = userService.searchUsers(searchEmail);
		return ApiResponse.<List<UserSearchResponse>>builder().success(true).message("").data(foundUsers).build();
	}

	@GetMapping("/me")
	public ApiResponse<MeResponse> me() {
		ApiResponse<MeResponse> res = new ApiResponse<>(true, "", userService.me());
		return res;
	}

	@PatchMapping(value = "/me/profile-image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ApiResponse<String> updateUserProfileImage(@RequestPart("file") MultipartFile file) throws IOException {
		String newProfilePath = userService.updateUserProfileImage(file);
		return new ApiResponse<String>(true, "Profile updated successfuly", newProfilePath);
	}

	@PreAuthorize("hasRole('ADMIN')")
	@DeleteMapping("/{userId}")
	public String deleteUser(@PathVariable Long userId) {
		return "Admin only operation - delete user with id: " + userId;
	}
}
