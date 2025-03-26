package dev.kood.match_me.repository;

import dev.kood.match_me.entities.Connection;
import dev.kood.match_me.entities.Connection.ConnectionStatus;
import dev.kood.match_me.entities.Connection.ResponseStatus;
import dev.kood.match_me.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ConnectionRepository extends JpaRepository<Connection, Long> {

	// Get pending connections for a given user
	List<Connection> findByUser1AndResponse(User user, ResponseStatus response);

	List<Connection> findByUser2AndResponse(User user, ResponseStatus response);

	// Fetch pending connections for a user
	@Query("SELECT c FROM Connection c WHERE c.status = :status AND (c.user1 = :user OR c.user2 = :user)")
	List<Connection> findByStatusAndUser(@Param("status") ConnectionStatus status, @Param("user") User user);

	Optional<Connection> findByUser1AndUser2(User user1, User user2);

	Optional<Connection> findByUser2AndUser1(User user1, User user2);

}