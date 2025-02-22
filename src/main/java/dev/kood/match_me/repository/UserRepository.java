package dev.kood.match_me.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import dev.kood.match_me.entities.User;

public interface UserRepository extends JpaRepository<User, Long> {
    List<User> findAll();
}