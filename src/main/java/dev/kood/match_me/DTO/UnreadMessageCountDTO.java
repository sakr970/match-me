package dev.kood.match_me.DTO;

public class UnreadMessageCountDTO {
    private Long conversationId;
    private int unreadCount;

    public UnreadMessageCountDTO() {}

    public UnreadMessageCountDTO(Long conversationId, int unreadCount) {
        this.conversationId = conversationId;
        this.unreadCount = unreadCount;
    }

    public Long getConversationId() {
        return conversationId;
    }

    public void setConversationId(Long conversationId) {
        this.conversationId = conversationId;
    }

    public int getUnreadCount() {
        return unreadCount;
    }

    public void setUnreadCount(int unreadCount) {
        this.unreadCount = unreadCount;
    }
}

