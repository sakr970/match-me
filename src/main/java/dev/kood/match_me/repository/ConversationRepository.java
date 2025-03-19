package dev.kood.match_me.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import dev.kood.match_me.entities.Conversation;
import dev.kood.match_me.entities.User;

public interface ConversationRepository extends JpaRepository<Conversation, Long>{
    boolean existsByUser1AndUser2(User user1, User user2);
}
