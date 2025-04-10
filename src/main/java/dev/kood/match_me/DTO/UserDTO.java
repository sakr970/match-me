package dev.kood.match_me.DTO;

import java.util.List;
import lombok.Data;

@Data
public class UserDTO {
    private Long id;
    private String email;
    private String username;
    private List<String> likes;
    private String profilePicture;
    private String bio;
    private String city;

    public UserDTO(Long id, String username, String email, List<String> likes, String profilePicture, String bio, String city) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.likes = likes;
        this.profilePicture = profilePicture;
        this.bio = bio;
        this.city = city;
    }

    public UserDTO(Long id, String username, String email) {
        this.id = id;
        this.username = username;
        this.email = email;
    }
    

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }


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

    public List<String> getLikes() {
        return likes;
    }

    public void setLikes(List<String> likes) {
        this.likes = likes;
    }

    public String getProfilePicture() {
        return profilePicture;
    }

    public void setProfilePicture(String profilePicture) {
        this.profilePicture = profilePicture;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }
}
