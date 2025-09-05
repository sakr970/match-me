package dev.kood.match_me.entities;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import lombok.Data;

@Entity
@Data
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String email;
    private String username;
    private String password;
    private List<String> likes;
    private String profilePicture;
    private String about;
    private String city;
    private Double longitude;
    private Double latitude;
    private Double radius;
    private String targetLike;

    @Transient
    private OnlineStatus onlineStatus = OnlineStatus.OFFLINE;

    @Transient
    private long lastActiveTimestamp;

    // conversations where user is 'user1'
    @OneToMany(mappedBy = "user1")
    private List<Conversation> conversationsInitiated;

    // conversations where the user is 'user2'
    @OneToMany(mappedBy = "user2")
    private List<Conversation> conversationsReceived;

}