package dev.kood.match_me.repository;

import dev.kood.match_me.entities.Connection;
import dev.kood.match_me.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ConnectionRepository extends JpaRepository<Connection, Long> {

	// Find connection by ordered pair
	Optional<Connection> findByUser1AndUser2(User user1, User user2);

	List<Connection> findByUser1AndResponseUser1(User user, String response);

	List<Connection> findByUser2AndResponseUser2(User user, String response);

}