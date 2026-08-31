package com.obito.sawlChat.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.obito.sawlChat.models.Conversation;

@Repository
public interface ConversationRepo extends JpaRepository<Conversation, Long> {

	@Query(value = """
			select distinct c
			from ConversationMember cm
			join cm.conversation c
			left join fetch c.members members
			left join fetch members.user
			where cm.user.id = :userId
			""")
	public List<Conversation> findUserConversations(@Param("userId") Long userId);

}
