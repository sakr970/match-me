package dev.kood.match_me.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import dev.kood.match_me.entities.User;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);

    User findByUsername(String username);

    Optional<User> findById(Long userId);
}