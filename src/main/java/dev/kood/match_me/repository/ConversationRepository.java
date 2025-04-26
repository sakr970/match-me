package dev.kood.match_me.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import dev.kood.match_me.entities.Conversation;
import dev.kood.match_me.entities.User;
import java.util.List;
import java.util.Optional;

public interface ConversationRepository extends JpaRepository<Conversation, Long>{
    boolean existsByUser1AndUser2(User user1, User user2);
    List<Conversation> findByUser1(User user);
    List<Conversation> findByUser2(User user);

    @Query("SELECT c FROM Conversation c WHERE (c.user1 = :userA AND c.user2 = :userB) OR (c.user1 = :userB AND c.user2 = :userA)")
    Optional<Conversation> findConversationBetweenUsers(@Param("userA") User userA, @Param("userB") User userB);
}

