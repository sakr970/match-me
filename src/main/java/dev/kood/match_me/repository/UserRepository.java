package dev.kood.match_me.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import dev.kood.match_me.entities.User;

public interface UserRepository extends JpaRepository<User, Long> {
    User findByEmail(String email);

    User findByUsername(String username);

    User findByUserId(Long currentUserId);
}