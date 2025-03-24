package dev.kood.match_me.DTO;

import dev.kood.match_me.entities.Conversation;

public class ConversationDTO {
    private Long id;
    private Long user1Id;
    private Long user2Id;
    private String user1Username;
    private String user2Username;

    public ConversationDTO(Conversation conversation) {
        this.id = conversation.getId();
        this.user1Id = conversation.getUser1().getId();
        this.user2Id = conversation.getUser2().getId();
        this.user1Username = conversation.getUser1().getUsername();
        this.user2Username = conversation.getUser2().getUsername();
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
}
