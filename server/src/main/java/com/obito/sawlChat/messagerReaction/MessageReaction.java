package com.obito.sawlChat.messagerReaction;

import com.obito.sawlChat.message.Message;
import com.obito.sawlChat.messagerReaction.enums.MessageReactionType;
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
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
// unique constraints so the user have one reaction in a single message
@Table(name = "message_reactions", uniqueConstraints = {
		@UniqueConstraint(columnNames = {
				"message_id",
				"user_id"
		})
})
@Entity
@Builder
public class MessageReaction {
	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "msg_reaction_sequence")
	@SequenceGenerator(name = "msg_reaction_sequence", sequenceName = "msg_reaction_sequence", allocationSize = 25, initialValue = 1000)
	private Long id;

	@Enumerated(EnumType.STRING)
	private MessageReactionType reactionType;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "user_id", nullable = false)
	private User user;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "message_id", nullable = false)
	private Message message;
}
