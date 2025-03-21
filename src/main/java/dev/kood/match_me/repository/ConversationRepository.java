package dev.kood.match_me.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import dev.kood.match_me.entities.Conversation;
import dev.kood.match_me.entities.User;
import java.util.List;

public interface ConversationRepository extends JpaRepository<Conversation, Long>{
    boolean existsByUser1AndUser2(User user1, User user2);
    List<Conversation> findByUser1(User user);
    List<Conversation> findByUser2(User user);
}
