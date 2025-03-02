package dev.kood.match_me.DTO;

public class RecommendationDTO {
    private Long userId;
    private int score; // number of matching interests

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }
}