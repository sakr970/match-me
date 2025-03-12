package dev.kood.match_me.DTO;

import java.util.List;
import lombok.Data;

@Data
public class UserDTO {
    private String email;
    private String username;
    private List<String> likes;
    private String profilePicture;

    public UserDTO(String username, String email, List<String> likes, String profilePicture) {
        this.username = username;
        this.email = email;
        this.likes = likes;
        this.profilePicture = profilePicture;
    }
}
