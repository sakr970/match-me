package dev.kood.match_me.service;

import dev.kood.match_me.configuration.GeoUtils;
import dev.kood.match_me.configuration.ScoreUtils;
import dev.kood.match_me.entities.Connection;
import dev.kood.match_me.entities.User;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
import java.util.stream.Collectors;
import dev.kood.match_me.repository.*;

@Service
public class RecommendationService {
	@Autowired
	private UserRepository userRepository;

	@Autowired
	private ConnectionRepository connectionRepository;

	// Generate a list of 10 highest matching users for the given user
	@Transactional
	public void generateConnections(User currentUser) {
		// if (!currentUser.isProfileComplete()) return;

		List<User> allUsers = userRepository.findAll();
		List<Connection> newConnections = new ArrayList<>();

		for (User other : allUsers) {
			if (other.getUserId().equals(currentUser.getUserId()))
				continue;
			// if (!other.isProfileComplete()) continue;

			// Check distance within 200 km
			double distance = GeoUtils.distanceInKm(
					currentUser.getLatitude(),
					currentUser.getLongitude(),
					other.getLatitude(),
					other.getLongitude());
			if (distance > 200)
				continue;

			int score = ScoreUtils.matchingScore(currentUser, other);
			if (score < 2)
				continue;

			// Always store the pair in the same order (lower userId first)
			User user1 = currentUser.getUserId() < other.getUserId() ? currentUser : other;
			User user2 = currentUser.getUserId() < other.getUserId() ? other : currentUser;

			// Check if connection already exists
			Optional<Connection> existingConnection = connectionRepository.findByUser1AndUser2(user1, user2);
			if (existingConnection.isPresent())
				continue;

			Connection connection = new Connection();
			connection.setUser1(user1);
			connection.setUser2(user2);
			connection.setMatchScore(score);
			connection.setDistance(distance);
			connection.setResponseUser1("PENDING");
			connection.setResponseUser2("PENDING");
			connection.setConnectionStatus("PENDING");
			newConnections.add(connection);
		}

		// Sort connections by score and select highest 15 score
		List<Connection> sortedConnections = newConnections.stream()
				.sorted(Comparator.comparingInt(Connection::getScore).reversed())
				.limit(15)
				.collect(Collectors.toList());

		connectionRepository.saveAll(sortedConnections);
	}

	// Get a list of all connections for the given user
	// Only connections that are still "pending" overall are promoted.
	public List<Connection> getRecommendations(User currentUser) {
		// Generate connections if they have not been created yet.
		generateConnections(currentUser);

		List<Connection> pendingForUser = new ArrayList<>();
		pendingForUser.addAll(connectionRepository.findByUser1AndResponseUser1(currentUser, "PENDING"));
		pendingForUser.addAll(connectionRepository.findByUser2AndResponseUser2(currentUser, "PENDING"));

		pendingForUser = pendingForUser.stream()
				.sorted(Comparator.comparingInt(Connection::getScore).reversed())
				.limit(10)
				.collect(Collectors.toList());

		return pendingForUser;
	}

	// Process user response to recommendations
	@Transactional
	public void respondToConnection(User currentUser, Long connectionId, boolean accept) {
		Optional<Connection> optionalConnection = connectionRepository.findById(connectionId);
		if (!optionalConnection.isPresent()) {
			throw new RuntimeException("Connection not found");
		}
		Connection connection = optionalConnection.get();

		// Determine which user is responding and update their response accordingly.
		if (connection.getUser1().getUserId().equals(currentUser.getUserId())) {
			if (accept) {
				connection.setResponseUser1("ACCEPT");
			} else {
				connection.setResponseUser1("DECLINE");
			}

		} else if (connection.getUser2().getUserId().equals(currentUser.getUserId())) {
			if (accept) {
				connection.setResponseUser2("ACCEPT");
			} else {
				connection.setResponseUser2("DECLINE");
			}

		} else {
			throw new RuntimeException("User not part of connection");
		}

		// If both users have accepted, update connection status to "ACCEPT"
		if (connection.getResponseUser1().equals("ACCEPT") && connection.getResponseUser2().equals("ACCEPT")) {
			connection.setConnectionStatus("ACCEPT");
		} else if (connection.getResponseUser1().equals("DECLINE") || connection.getResponseUser2().equals("DECLINE")) {
			connection.setConnectionStatus("DECLINE");
		} else {
			connection.setConnectionStatus("PENDING");
		}
		// Update connection in the database.
		connectionRepository.save(connection);
	}
}
