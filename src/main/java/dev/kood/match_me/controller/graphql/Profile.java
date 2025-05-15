package dev.kood.match_me.controller.graphql;
import dev.kood.match_me.entities.User;

public class Profile {
    private Long id;
    private String bio;
    private String city;
    private User user;

    public Profile(Long id, String bio, String city, User user) {
        this.id = id;
        this.bio = bio;
        this.city = city;
        this.user = user;
    }

    public Long getId() {
        return id;
    }

    public String getBio() {
        return bio;
    }

    public String getCity() {
        return city;
    }

    public User getUser() {
        return user;
    }

}
