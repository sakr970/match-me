package dev.kood.match_me.repository;

import dev.kood.match_me.entities.Connection;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ConnectionRepository extends JpaRepository<Connection, Long> {

	// Check if connection between two users exists
	@Query("SELECT c FROM Connection c " +
			"WHERE (c.user1.userId = :userId1 AND c.user2.userId = :userId2) " +
			"   OR (c.user1.userId = :userId2 AND c.user2.userId = :userId1)")
	Optional<Connection> findByUsers(@Param("userId1") Long userId1,
			@Param("userId2") Long userId2);

	@Query("SELECT c FROM Connection c " +
			"WHERE (c.user1.userId = :userId OR c.user2.userId = :userId) " +
			"AND c.status = 'ACCEPTED'")
	List<Connection> findAcceptedConnections(@Param("userId") Long userId);

}