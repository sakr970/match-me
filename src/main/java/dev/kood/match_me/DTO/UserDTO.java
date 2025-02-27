package dev.kood.match_me.DTO;
public class UserDTO {
    private String email;
    private String username;

    public UserDTO(String username, String email) {
        this.username = username;
        this.email = email;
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
}
