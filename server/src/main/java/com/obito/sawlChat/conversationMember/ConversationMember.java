package com.obito.sawlChat.conversationMember;

import com.obito.sawlChat.conversation.Conversation;
import com.obito.sawlChat.conversationMember.enums.ConversationMemberRole;
import com.obito.sawlChat.user.User;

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
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
// unique constaints so the same user can't join same conversation twice
@Entity
@Table(name = "conversation_members", uniqueConstraints = @UniqueConstraint(columnNames = {
		"conversation_id",
		"user_id"
}))
@Builder
public class ConversationMember {
	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "conversation_id", nullable = false)
	private Conversation conversation;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "user_id", nullable = false)
	private User user;

	@Enumerated(EnumType.STRING)
	private ConversationMemberRole role;
}
