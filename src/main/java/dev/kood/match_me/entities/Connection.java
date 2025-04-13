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
