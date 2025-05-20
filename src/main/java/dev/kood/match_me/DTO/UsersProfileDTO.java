package dev.kood.match_me.DTO;

import lombok.Data;

@Data
public class UsersProfileDTO {
    private Long id;
    private String aboutMe;
    
    public UsersProfileDTO(Long id, String aboutMe) {
        this.id = id;
        this.aboutMe = aboutMe;
    }

}
