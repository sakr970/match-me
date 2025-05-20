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
    private String aboutMe;
    private String city;
    private Double radius;
    private Double longitude;
    private Double latitude;

    public UserDTO(Long id, String username, List<String> likes, String profilePicture, String aboutMe, String city, Double radius) {
        this.id = id;
        this.username = username;
        this.likes = likes;
        this.profilePicture = profilePicture;
        this.aboutMe = aboutMe;
        this.city = city;
        this.radius = radius;
    }

    public UserDTO(Long id, String email, String username, List<String> likes, String profilePicture, String aboutMe, String city, Double radius, Double longitude, Double latitude) {
        this.id = id;
        this.email = email;
        this.username = username;
        this.likes = likes;
        this.profilePicture = profilePicture;
        this.aboutMe = aboutMe;
        this.city = city;
        this.radius = radius;
        this.longitude = longitude;
        this.latitude = latitude;
    }

    public UserDTO(Long id) {
        this.id = id;
    }

}
