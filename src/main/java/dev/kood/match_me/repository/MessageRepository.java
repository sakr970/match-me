package dev.kood.match_me.repository;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import dev.kood.match_me.entities.Conversation;
import dev.kood.match_me.entities.Message;
import dev.kood.match_me.entities.User;
import java.util.List;

public interface MessageRepository extends JpaRepository<Message, Long> {
    Message findBySenderId(Message message);
    List<Message> findByConversationOrderByTimestampAsc(Conversation conversation, Pageable pageable);
    List<Message> findByConversationOrderByTimestampAsc(Conversation conversation);

    //counting unread messages where the user is recipient in a specific conversation
    @Query("SELECT COUNT(m) FROM Message m WHERE m.conversation = :conversation AND m.sender != :user AND m.read = false")
    int countUnreadMessagesForRecipient(@Param("conversation") Conversation conversation, @Param("user") User user);

    //find all unread messages where user is recipient
    List<Message> findByConversationAndSenderNotAndReadFalse(Conversation conversation, User user);

    //count all unread messages from all conversations where user is recipient
    @Query("SELECT COUNT(m) FROM Message m WHERE (m.conversation.user1 = :user OR m.conversation.user2 = :user) AND m.sender != :user AND m.read = false")
    int countAllUnreadMessagesForUser(@Param("user") User user);

    int countByConversation(Conversation conversation);
}