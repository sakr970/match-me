package dev.kood.match_me.DTO;

import dev.kood.match_me.entities.User;
import lombok.Data;

@Data
public class UserProfileDTO {
    private Long id;
    private String profilePicture;
    private String city;
    private Double radius;
    private User user;

    public UserProfileDTO(Long id, String profilePicture, String city, Double radius, User user) {
        this.id = id;
        this.profilePicture = profilePicture;
        this.city = city;
        this.radius = radius;
        this.user = user;
    }

}
