package dev.kood.match_me.DTO;

import java.util.List;
import lombok.Data;

@Data
public class UsersBioDTO {
    private Long id;
    private List<String> likes;

    public UsersBioDTO(Long id, List<String> likes) {
        this.id = id;
        this.likes = likes;
    }

}
