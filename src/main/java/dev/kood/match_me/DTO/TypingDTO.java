package dev.kood.match_me.DTO;

public class TypingDTO {
    private Long userId;
    private boolean isTyping;

    public TypingDTO() {}

    public TypingDTO(Long userId, boolean isTyping) {
        this.userId = userId;
        this.isTyping = isTyping;
    }

    public Long getUserID() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public boolean isTyping() {
        return isTyping;
    }

    public void setIsTyping(boolean isTyping) {
        this.isTyping = isTyping;
    }
}
