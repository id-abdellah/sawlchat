package com.obito.sawlChat.messageAttachment;

import com.obito.sawlChat.message.Message;
import com.obito.sawlChat.messageAttachment.enums.MessageAttachmentType;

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
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "message_attachments")
@Entity
@Builder
public class MessageAttachment {
	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "msg_attachment_sequence")
	@SequenceGenerator(name = "msg_attachment_sequence", sequenceName = "msg_attachment_sequence", allocationSize = 25, initialValue = 1000)
	private Long id;

	@Enumerated(EnumType.STRING)
	private MessageAttachmentType type;

	private String url;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "message_id", nullable = false)
	private Message message;
}
