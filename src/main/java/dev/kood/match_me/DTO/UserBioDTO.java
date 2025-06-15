package dev.kood.match_me.DTO;

import java.util.List;

import dev.kood.match_me.entities.User;
import lombok.Data;

@Data
public class UserBioDTO {
    private Long id;
    private List<String> likes;
    private String about;
    private User user;

    public UserBioDTO(Long id, List<String> likes, String about, User user) {
        this.id = id;
        this.likes = likes;
        this.about = about;
        this.user = user;
    }

}
