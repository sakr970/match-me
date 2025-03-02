package dev.kood.match_me.entities;

import jakarta.persistence.*;

@Entity
@Table(name = "connections")
public class Connection {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // two user in potintial connection
    @ManyToOne
    @JoinColumn(name = "user1_id")
    private User user1;

    @ManyToOne
    @JoinColumn(name = "user2_id")
    private User user2;

    // Whether user accepte or not
    private boolean user1Accept = false;
    private boolean user2Accept = false;

    // Status: "PENDING", "ACCEPTED", "DECLINED"
    private String status = "PENDING";

    // Getters and setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getUser1() {
        return user1;
    }

    public void setUser1(User user1) {
        this.user1 = user1;
    }

    public User getUser2() {
        return user2;
    }

    public void setUser2(User user2) {
        this.user2 = user2;
    }

    public boolean isUser1Accept() {
        return user1Accept;
    }

    public void setUser1Accept(boolean user1Accept) {
        this.user1Accept = user1Accept;
    }

    public boolean isUser2Accept() {
        return user2Accept;
    }

    public void setUser2Accept(boolean user2Accept) {
        this.user2Accept = user2Accept;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
