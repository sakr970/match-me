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

	// List<Connection> findByUser1AndStatus(User user, ConnectionStatus status);

	// List<Connection> findByUser2AndStatus(User user, ConnectionStatus status);

	// Fetch pending connections for a user
	@Query("SELECT c FROM Connection c WHERE c.status = :status AND (c.user1 = :user OR c.user2 = :user)")
	List<Connection> findByStatusAndUser(@Param("status") ConnectionStatus status, @Param("user") User user);

	Optional<Connection> findByUser1AndUser2(User user1, User user2);

}