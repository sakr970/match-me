package dev.kood.match_me.repository;

import dev.kood.match_me.entities.Connection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ConnectionRepository extends JpaRepository<Connection, Long> {

    // Check if connection between two users exists
    @Query("SELECT CASE WHEN COUNT (c) > 0 THEN true ELSE false END FROM Connection c"
            + "WHERE c.user1.id = :userId1 AND c.user2.id = :userId2"
            + "OR c.user1.id = :userId2 AND c.user2.id = :userId1")
    boolean existsConnection(@Param("userId1") Long userId1, @Param("userId2") Long userId2);
}