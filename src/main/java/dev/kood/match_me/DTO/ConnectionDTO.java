package dev.kood.match_me.DTO;

import lombok.Data;

@Data
public class ConnectionDTO {

  private Long userId;

  public ConnectionDTO(Long userId) {
    this.userId = userId;
  }
}
