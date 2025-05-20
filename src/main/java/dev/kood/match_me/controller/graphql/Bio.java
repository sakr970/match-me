package dev.kood.match_me.controller.graphql;
import dev.kood.match_me.entities.User;

public class Bio {
    private Long id;
    private String aboutMe;
    private User user;

    public Bio(Long id, String aboutMe, User user) {
        this.id = id;
        this.aboutMe = aboutMe;
        this.user = user;
    }

    public Long getId() {
        return id;
    }

    public String getAboutMe() {
        return aboutMe;
    }

    public User getUser() {
        return user;
    }
}
