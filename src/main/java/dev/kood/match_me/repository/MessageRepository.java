package dev.kood.match_me.repository;
import org.springframework.data.jpa.repository.JpaRepository;

import dev.kood.match_me.entities.Conversation;
import dev.kood.match_me.entities.Message;
import java.util.List;

public interface MessageRepository extends JpaRepository<Message, Long> {
    Message findBySenderId(Message message);
    List<Message> findByConversationOrderByTimestampAsc(Conversation conversation);
}
