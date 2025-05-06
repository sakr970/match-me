package dev.kood.match_me.repository;

import dev.kood.match_me.entities.Connection;
import dev.kood.match_me.entities.Connection.ConnectionStatus;
import dev.kood.match_me.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ConnectionRepository extends JpaRepository<Connection, Long> {

	@Query("SELECT c FROM Connection c WHERE c.status = :status AND (c.user1 = :user OR c.user2 = :user)")
	List<Connection> findByStatusAndUser(@Param("status") ConnectionStatus status, @Param("user") User user);

	@Query("SELECT c FROM Connection c WHERE " +
			"(c.user1 = :user1 AND c.user2 = :user2) OR " +
			"(c.user1 = :user2 AND c.user2 = :user1)")
	Optional<Connection> findByUser1AndUser2(User user1, User user2);

	@Query("SELECT c FROM Connection c WHERE c.user1 = :user OR c.user2 = :user")
	List<Connection> findAllByUser(@Param("user") User user);
}