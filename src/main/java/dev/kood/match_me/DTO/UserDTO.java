package dev.kood.match_me.DTO;

import java.util.List;

public class UserDTO {
    private String email;
    private String username;
    private List<String> likes;

    public UserDTO(String username, String email, List<String> likes) {
        this.username = username;
        this.email = email;
        this.likes = likes;
    }
    // Getters and Setters
    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }
    public List<String> getLikes() {
        return likes;
    }

    public void setLikes(List<String> likes) {
        this.likes = likes;
    }
}
