package com.obito.sawlChat.user;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
	Optional<User> findById(Long userId);

	Optional<User> findByEmail(String email);

	public List<User> findByEmailEqualsIgnoreCase(String emailSearch);

	public List<User> findByIdIn(List<Long> idList);

	public List<User> findByEmailIn(List<String> emailList);

	public boolean existsByEmail(String email);

	public boolean existsById(Long id);
}
