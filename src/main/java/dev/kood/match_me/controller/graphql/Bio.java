package dev.kood.match_me.controller.graphql;
import dev.kood.match_me.entities.User;

public class Bio {
    private Long id;
    private String bio;
    private User user;

    public Bio(Long id, String bio, User user) {
        this.id = id;
        this.bio = bio;
        this.user = user;
    }

    public Long getId() {
        return id;
    }

    public String getBio() {
        return bio;
    }

    public User getUser() {
        return user;
    }
}
