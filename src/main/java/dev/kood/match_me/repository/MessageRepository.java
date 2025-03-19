package dev.kood.match_me.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import dev.kood.match_me.entities.Message;

public interface MessageRepository extends JpaRepository<Message, Long> {
    Message findBySenderId(Message message);
}
