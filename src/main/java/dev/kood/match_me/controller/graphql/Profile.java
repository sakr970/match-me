package dev.kood.match_me.controller.graphql;
import dev.kood.match_me.entities.User;

public class Profile {
    private Long id;
    private String aboutMe;
    private String city;
    private User user;

    public Profile(Long id, String aboutMe, String city, User user) {
        this.id = id;
        this.aboutMe = aboutMe;
        this.city = city;
        this.user = user;
    }

    public Long getId() {
        return id;
    }

    public String getAboutMe() {
        return aboutMe;
    }

    public String getCity() {
        return city;
    }

    public User getUser() {
        return user;
    }

}
