package dev.kood.match_me.entities;

import dev.kood.match_me.configuration.StringListConverter;
import jakarta.persistence.*;
import lombok.Data;
import java.util.List;

@Entity
@Data
@Table(name = "profiles")
public class Profile {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long profileId;

    // one-to-one relationship with User
    @OneToOne
    @JoinColumn(name = "userId", unique = true)
    private User user;

    // Store lat/long for location
    private Double latitude;
    private Double longitude;

    @Column(length = 1024)
    private String bio;

    // Exactly 5 interests stored in a single column as a comma-separated string.
    @Convert(converter = StringListConverter.class)
    @Column(name = "interests", length = 1024)
    private List<String> interests;

    // Getters and setters
    public Long getProfileId() {
        return profileId;
    }

    public void setProfileId(Long profileId) {
        this.profileId = profileId;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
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
