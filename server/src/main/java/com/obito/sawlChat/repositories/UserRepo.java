package com.obito.sawlChat.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.obito.sawlChat.models.User;

@Repository
public interface UserRepo extends JpaRepository<User, Long> {
	Optional<User> findById(Long userId);

	Optional<User> findByEmail(String email);

	public List<User> findByEmailEqualsIgnoreCase(String emailSearch);

	public List<User> findByIdIn(List<Long> idList);

	public List<User> findByEmailIn(List<String> emailList);

	public boolean existsByEmail(String email);

	public boolean existsById(Long id);
}
