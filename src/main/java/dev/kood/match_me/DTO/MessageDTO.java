package dev.kood.match_me.DTO;
import java.time.LocalDateTime;

public class MessageDTO {
    private Long senderId;
    private String content;
    private LocalDateTime timestamp;
    private boolean read;

    public MessageDTO() {}

    public MessageDTO(Long senderId, String content, LocalDateTime timestamp, boolean read) {
        this.senderId = senderId;
        this. content = content;
        this.timestamp = timestamp;
        this.read = read;
    }

    public Long getSenderId() {
        return senderId;
    }

    public void setSenderId(Long senderId) {
        this.senderId = senderId;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public boolean isRead() {
        return read;
    }

    public void setRead(boolean read) {
        this.read = read;
    }
}
