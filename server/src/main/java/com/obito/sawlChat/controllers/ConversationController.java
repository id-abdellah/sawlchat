package com.obito.sawlChat.controllers;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.obito.sawlChat.dto.ApiResponse;
import com.obito.sawlChat.dto.ConversationDTOs.AddUsersToGroupConversationRequest;
import com.obito.sawlChat.dto.ConversationDTOs.ConversationResponse;
import com.obito.sawlChat.dto.ConversationDTOs.CreateConversationRequest;
import com.obito.sawlChat.dto.WsChatMessageDTOs.WsChatMessageResponse;
import com.obito.sawlChat.services.ConversationService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/conversation")
@RequiredArgsConstructor
public class ConversationController {

	private final ConversationService conversationService;

	@PostMapping
	public ResponseEntity<ApiResponse<Void>> createConversation(@Valid @RequestBody CreateConversationRequest body) {
		conversationService.createConversation(body);
		return ResponseEntity
				.status(HttpStatus.CREATED)
				.body(new ApiResponse<Void>(true, "conversation created!", null));
	}

	@GetMapping
	public ApiResponse<List<ConversationResponse>> getUserConversations() {
		List<ConversationResponse> conversationsList = conversationService.getUserConversations();
		return new ApiResponse<List<ConversationResponse>>(true, null, conversationsList);
	}

	/** Adding new users/user to a group conversation */
	@PostMapping("/{conversationId}/members")
	public ApiResponse<Void> addUsersToGroupConversation(@Valid @RequestBody AddUsersToGroupConversationRequest body) {
		conversationService.addUsersToGroupConversation(body);
		return new ApiResponse<Void>(true, "users added!", null);
	}

	/** get messages of a conversation */
	@GetMapping("/{conversationId}/messages")
	public ApiResponse<List<WsChatMessageResponse>> getConversationMessages(@PathVariable Long conversationId) {
		List<WsChatMessageResponse> messages = conversationService.getConversationMessages(conversationId);
		ApiResponse<List<WsChatMessageResponse>> res = new ApiResponse<List<WsChatMessageResponse>>(true, null,
				messages);
		return res;
	}
}
