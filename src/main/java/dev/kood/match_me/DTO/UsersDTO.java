package dev.kood.match_me.DTO;

import lombok.Data;

@Data
public class UsersDTO {
    private Long id;
    private String email;
    private String username;
    private String profilePicture;
    private String targetLike;

    public UsersDTO(Long id, String email, String username, String profilePicture, String targetLike) {
        this.id = id;
        this.email = email;
        this.username = username;
        this.profilePicture = profilePicture;
        this.targetLike = targetLike;
    }

    public UsersDTO(Long id, String username, String profilePicture) {
        this.id = id;
        this.username = username;
        this.profilePicture = profilePicture;
    }

}
