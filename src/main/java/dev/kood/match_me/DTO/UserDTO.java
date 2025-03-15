package dev.kood.match_me.DTO;

import java.util.List;
import lombok.Data;

@Data
public class UserDTO {
    private String email;
    private String username;
    private List<String> likes;
    private String profilePicture;
    private String bio;
    private String location;

    public UserDTO(String username, String email, List<String> likes, String profilePicture, String bio, String location) {
        this.username = username;
        this.email = email;
        this.likes = likes;
        this.profilePicture = profilePicture;
        this.bio = bio;
        this.location = location;
    }
}
