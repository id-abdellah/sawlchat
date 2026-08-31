package com.obito.sawlChat.controllers;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.obito.sawlChat.dto.ApiResponse;
import com.obito.sawlChat.dto.ConversationDTOs.AddPrivateConversationRequest;
import com.obito.sawlChat.dto.ConversationDTOs.ConversationResponse;
import com.obito.sawlChat.services.ConversationService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/conversation")
@RequiredArgsConstructor
public class ConversationController {

	private final ConversationService conversationService;

	@PostMapping("/private")
	public ApiResponse<Void> addPrivateConversation(@Valid @RequestBody AddPrivateConversationRequest body) {
		conversationService.addPrivateConversation(body);
		return new ApiResponse<Void>(true, "conversation added", null);
	}

	@GetMapping("/all")
	public ApiResponse<List<ConversationResponse>> getUserConversations() {
		List<ConversationResponse> conversationsList = conversationService.getUserConversations();
		return new ApiResponse<List<ConversationResponse>>(true, null, conversationsList);
	}

}
