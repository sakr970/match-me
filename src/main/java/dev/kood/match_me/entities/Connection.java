package dev.kood.match_me.entities;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
@Table(name = "connection")
public class Connection {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	// The two users involved in the connection
	@ManyToOne
	private User user1;

	@ManyToOne
	private User user2;

	// Computed matching score (0-5)
	@Column(nullable = false)
	private int matchingScore;

	// Distance (in kilometers) calculated via Haversine formula
	@Column(nullable = false)
	private double distance;

	// Response status for each user (pending, accepted, declined)
	@Enumerated(EnumType.STRING)
	private ResponseStatus user1Response;

	@Enumerated(EnumType.STRING)
	private ResponseStatus user2Response;

	@Enumerated(EnumType.STRING)
	private ConnectionStatus status;

	public enum ResponseStatus {
		PENDING, ACCEPTED, DECLINED;
	}

	public enum ConnectionStatus {
		WAITING, CONNECTED, REJECTED;
	}
}
/*
 * // Getters and setters
 * public Long getId() {
 * return id;
 * }
 * 
 * public void setId(Long id) {
 * this.id = id;
 * }
 * 
 * public User getUser1() {
 * return user1;
 * }
 * 
 * public void setUser1(User user1) {
 * this.user1 = user1;
 * }
 * 
 * public User getUser2() {
 * return user2;
 * }
 * 
 * public void setUser2(User user2) {
 * this.user2 = user2;
 * }
 * 
 * public int getMatchingScore() {
 * return matchingScore;
 * }
 * 
 * public void setMatchingScore(int matchingScore) {
 * this.matchingScore = matchingScore;
 * }
 * 
 * public double getDistance() {
 * return distance;
 * }
 * 
 * public void setDistance(double distance) {
 * this.distance = distance;
 * }
 * 
 * public ResponseStatus getUser1Response() {
 * return user1Response;
 * }
 * 
 * public void setUser1Response(ResponseStatus user1Response) {
 * this.user1Response = user1Response;
 * }
 * 
 * public ResponseStatus getUser2Response() {
 * return user2Response;
 * }
 * 
 * public void setUser2Response(ResponseStatus user2Response) {
 * this.user2Response = user2Response;
 * }
 * 
 * public ConnectionStatus getStatus() {
 * return status;
 * }
 * 
 * public void setStatus(ConnectionStatus status) {
 * this.status = status;
 * }
 */
