package dev.kood.match_me.DTO;

import java.util.List;

public class ProfileDTO {
    private String email;
    private String username;
    private Double latitude;
    private Double longitude;
    private String bio;
    private List<String> interests;

    public ProfileDTO(Long id, String email, String username, Double latitude, Double longitude, String bio,
            List<String> interests) {
        this.email = email;
        this.username = username;
        this.latitude = latitude;
        this.longitude = longitude;
        this.bio = bio;
        this.interests = interests;
    }

    // Getters and Setters
    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public Double getLatitude() {
        return latitude;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public List<String> getInterests() {
        return interests;
    }

    public void setInterests(List<String> interests) {
        this.interests = interests;
    }
}
