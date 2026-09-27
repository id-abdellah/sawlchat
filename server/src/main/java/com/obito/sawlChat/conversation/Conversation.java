package com.obito.sawlChat.conversation;

import java.time.Instant;
import java.util.List;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.obito.sawlChat.conversation.enums.ConversationType;
import com.obito.sawlChat.conversationMember.ConversationMember;
import com.obito.sawlChat.message.Message;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "conversations")
@Entity
@Builder
public class Conversation {
	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "conversation_sequence")
	@SequenceGenerator(name = "conversation_sequence", sequenceName = "conversation_sequence", allocationSize = 25, initialValue = 1000)
	private Long id;

	private String name;

	private String description;

	private String profileUrl;

	@Column(nullable = false)
	@Enumerated(EnumType.STRING)
	private ConversationType type;

	@CreationTimestamp
	private Instant createdAt;

	@UpdateTimestamp
	private Instant lastUpdatedAt;

	@OneToMany(mappedBy = "conversation", cascade = CascadeType.REMOVE)
	private List<Message> messages;

	@OneToMany(mappedBy = "conversation", cascade = CascadeType.REMOVE)
	private List<ConversationMember> members;
}
