package dev.kood.match_me.DTO;

import lombok.Data;

@Data
public class UsersProfileDTO {
    private Long id;
    private String bio;
    
    public UsersProfileDTO(Long id, String bio) {
        this.id = id;
        this.bio = bio;
    }

}
