package dev.kood.match_me.DTO;

import java.time.LocalDateTime;

import dev.kood.match_me.entities.Conversation;
import dev.kood.match_me.entities.Message;

public class ConversationDTO {
    private Long id;
    private Long user1Id;
    private Long user2Id;
    private String user1Username;
    private String user2Username;
    private LocalDateTime lastMessageTimestamp;

    public ConversationDTO(Conversation conversation) {
        this.id = conversation.getId();
        this.user1Id = conversation.getUser1().getId();
        this.user2Id = conversation.getUser2().getId();
        this.user1Username = conversation.getUser1().getUsername();
        this.user2Username = conversation.getUser2().getUsername();

        if (conversation.getMessages() != null && !conversation.getMessages().isEmpty()) {
            this.lastMessageTimestamp = conversation.getMessages().stream()
                .map(Message::getTimestamp)
                .max(LocalDateTime::compareTo)
                .orElse(null);
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUser1Id() {
        return user1Id;
    }

    public void setUser1Id(Long user1Id) {
        this.user1Id = user1Id;
    }

    public Long getUser2Id() {
        return user2Id;
    }

    public void setUser2Id(Long user2Id) {
        this.user2Id = user2Id;
    }

    public String getUser1Username() {
        return user1Username;
    }

    public void setUser1Username(String user1Username) {
        this.user1Username = user1Username;
    }

    public String getUser2Username() {
        return user2Username;
    }

    public void setUser2Username(String user2Username) {
        this.user2Username = user2Username;
    }

    public LocalDateTime getLastMessageTimestamp() {
        return lastMessageTimestamp;
    }

    public void setLastMessageTimestamp(LocalDateTime timestamp) {
        this.lastMessageTimestamp = timestamp;
    }
}
