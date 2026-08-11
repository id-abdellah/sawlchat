package com.obito.sawlChat.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.obito.sawlChat.models.User;

@Repository
public interface UserRepo extends JpaRepository<User, Long> {
	Optional<User> findById(Long userId);

	Optional<User> findByEmail(String email);

	public boolean existsByEmail(String email);

	public boolean existsById(Long id);
}
