package com.obito.sawlChat.models;

import java.time.Instant;
import java.util.List;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.obito.sawlChat.enums.MessageType;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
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
@Table(name = "messages")
@Entity
@Builder
public class Message {

	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "message_sequence")
	@SequenceGenerator(name = "message_sequence", sequenceName = "message_sequence", allocationSize = 25, initialValue = 1000)
	private Long id;

	@Column(columnDefinition = "TEXT")
	private String content;

	@Builder.Default
	private boolean isEdited = false;

	@Builder.Default
	private boolean starred = false;

	@Enumerated(EnumType.STRING)
	private MessageType type;

	@CreationTimestamp
	private Instant createdAt;

	@UpdateTimestamp
	private Instant lastUpdatedAt;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "sender_id", nullable = false)
	private User sender;

	@OneToMany(mappedBy = "message", cascade = CascadeType.REMOVE)
	private List<MessageReaction> messageReactions;

	@OneToMany(mappedBy = "message", cascade = CascadeType.REMOVE)
	private List<MessageAttachment> messageAttachments;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "conversation_id", nullable = false)
	private Conversation conversation;
}
