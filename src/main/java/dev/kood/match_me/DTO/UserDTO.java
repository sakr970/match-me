package dev.kood.match_me.DTO;

import java.util.List;
import lombok.Data;

@Data
public class UserDTO {
    private Long id;
    private String email;
    private String username;
    private List<String> likes;
    private String profilePicture;
    private String bio;
    private String city;
    private Double radius;

    public UserDTO(Long id, String username, List<String> likes, String profilePicture, String bio, String city, Double radius) {
        this.id = id;
        this.username = username;
        this.likes = likes;
        this.profilePicture = profilePicture;
        this.bio = bio;
        this.city = city;
        this.radius = radius;
    }

    public UserDTO(Long id) {
        this.id = id;
    }

}
