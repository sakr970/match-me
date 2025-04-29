package dev.kood.match_me.DTO;

import lombok.Data;

@Data
public class UsersLocationDTO {
    private Long id;
    private String city;
    private Double longitude;
    private Double latitude;
    private Double radius;
    
    public UsersLocationDTO(Long id, String city, Double longitude, Double latitude, Double radius) {
        this.id = id;
        this.city = city;
        this.longitude = longitude;
        this.latitude = latitude;
        this.radius = radius;
    }

}
