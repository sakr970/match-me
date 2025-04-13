package dev.kood.match_me.DTO;

import lombok.Data;

@Data
public class ConnectionDTO {

  private Long userId;
  private String username;
  private String profilePicture;

  public ConnectionDTO(Long userId, String username, String profilePicture) {
    this.userId = userId;
    this.username = username;
    this.profilePicture = profilePicture;
  }
}
