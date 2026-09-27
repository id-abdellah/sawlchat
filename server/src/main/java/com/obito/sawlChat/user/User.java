package com.obito.sawlChat.user;

import java.time.Instant;
import java.util.List;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.obito.sawlChat.conversationMember.ConversationMember;
import com.obito.sawlChat.message.Message;
import com.obito.sawlChat.messagerReaction.MessageReaction;
import com.obito.sawlChat.otp.EmailVerificationOTP;
import com.obito.sawlChat.user.enums.UserRole;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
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

@Entity
@Table(name = "users")
@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {
	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "user_sequence")
	@SequenceGenerator(name = "user_sequence", sequenceName = "user_sequence", allocationSize = 25, initialValue = 1000)
	private Long id;

	@Column(nullable = false)
	private String firstName;

	@Column(nullable = false)
	private String lastName;

	@Column(nullable = false)
	@Enumerated(EnumType.STRING)
	private UserRole role;

	@Column(unique = true, nullable = false)
	private String email;

	@Column(nullable = false)
	private String passwordHash;

	@Builder.Default
	private boolean active = true;

	@Builder.Default
	private String profileUrl = "/uploads/profiles/default-profile.jpg";

	@Column(nullable = false)
	@Builder.Default
	private boolean emailVerified = false;

	@CreationTimestamp
	@Column(nullable = false, updatable = false)
	private Instant createdAt;

	@UpdateTimestamp
	@Column(nullable = false, updatable = true)
	private Instant lastUpdatedAt;

	@OneToMany(mappedBy = "sender")
	private List<Message> messages;

	@OneToMany(mappedBy = "user")
	private List<MessageReaction> messageReactions;

	@OneToMany(mappedBy = "user")
	private List<ConversationMember> conversationMembers;

	@OneToMany(mappedBy = "user", fetch = FetchType.LAZY, cascade = CascadeType.REMOVE)
	private List<EmailVerificationOTP> emailVerificationOTPs;
}
