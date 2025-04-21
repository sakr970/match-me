package dev.kood.match_me.DTO;

public class TypingDTO {
    private Long userId;
    private boolean typing;

    public TypingDTO() {}

    public TypingDTO(Long userId, boolean typing) {
        this.userId = userId;
        this.typing = typing;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public boolean isTyping() {
        return typing;
    }

    public void setIsTyping(boolean isTyping) {
        this.typing = typing;
    }
}
