package dev.kood.match_me.entities;

import jakarta.persistence.*;

@Entity
public class Connection {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	// Always store the lower user id as user1 to enforce uniqueness.
	@ManyToOne
	@JoinColumn(name = "user1_id", nullable = false)
	private User user1;

	@ManyToOne
	@JoinColumn(name = "user2_id", nullable = false)
	private User user2;

	private int matchScore;
	private double distance;

	private String responseUser1; // "PENDING", "ACCEPT", or "DECLINE"
	private String responseUser2; // "PENDING", "ACCEPT", or "DECLINE"
	private String connectionStatus; // "PENDING", "ACCEPT", or "DECLINE"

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

	public int getScore() {
		return matchScore;
	}

	public void setMatchScore(int score) {
		this.matchScore = score;
	}

	public double getDistance() {
		return distance;
	}

	public void setDistance(double distance) {
		this.distance = distance;
	}

	public String getResponseUser1() {
		return responseUser1;
	}

	public void setResponseUser1(String responseUser1) {
		this.responseUser1 = responseUser1;
	}

	public String getResponseUser2() {
		return responseUser2;
	}

	public void setResponseUser2(String responseUser2) {
		this.responseUser2 = responseUser2;
	}

	public String getConnectionStatus() {
		return connectionStatus;
	}

	public void setConnectionStatus(String connectionStatus) {
		this.connectionStatus = connectionStatus;
	}
}
