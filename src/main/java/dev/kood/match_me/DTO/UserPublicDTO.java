package dev.kood.match_me.DTO;

import java.util.List;
import lombok.Data;

@Data
public class UserPublicDTO {
    private Long id;
    private String username;
    private List<String> likes;
    private String profilePicture;
    private String aboutMe;
    private String city;

    public UserPublicDTO(Long id, String username, List<String> likes, String profilePicture, String aboutMe, String city) {
        this.id = id;
        this.username = username;
        this.likes = likes;
        this.profilePicture = profilePicture;
        this.aboutMe = aboutMe;
        this.city = city;
    }

}
