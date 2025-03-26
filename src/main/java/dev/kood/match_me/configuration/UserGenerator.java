package dev.kood.match_me.configuration;

import java.util.*;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import dev.kood.match_me.entities.Connection;
import dev.kood.match_me.entities.Connection.ConnectionStatus;
import dev.kood.match_me.entities.Connection.ResponseStatus;
import dev.kood.match_me.entities.User;
import dev.kood.match_me.repository.ConnectionRepository;
import dev.kood.match_me.repository.UserRepository;
import jakarta.annotation.PostConstruct;

@Component
public class UserGenerator {

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private ConnectionRepository connectionRepository;

	@Autowired
	private BCryptPasswordEncoder passwordEncoder;

	private static final List<String> INTERESTS = Arrays.asList(
			"Painting", "Photography", "Drawing", "Graphic Design", "Crafting (DIY projects)",
			"Calligraphy", "Pottery", "Fashion Design", "Interior Decorating", "Jewelry Making",
			"Playing Guitar", "Singing", "Dancing (Hip-hop, Salsa, Ballet, etc.)", "DJing", "Acting",
			"Playing Piano", "Songwriting", "Stand-up Comedy", "Drumming", "Musical Theatre",
			"Running", "Yoga", "Hiking", "Swimming", "Weightlifting", "Cycling", "Rock Climbing",
			"Martial Arts", "Surfing", "Soccer", "Coding", "Learning Languages", "Reading (Books, Manga, etc.)",
			"Chess", "Blogging", "Video Editing", "3D Modeling", "Podcasting", "Investing", "Robotics",
			"Cooking", "Baking", "Mixology (Cocktails)", "Gardening", "Coffee Brewing", "Traveling",
			"Thrifting", "Vlogging", "Photography Food Styling", "Meditation");

	private static final List<String> CITIES = Arrays.asList(
			"New York", "Los Angeles", "Chicago", "Houston", "Phoenix", "Philadelphia", "San Antonio", "San Diego",
			"Dallas", "San Jose");

	private static final Random RANDOM = new Random();

	@PostConstruct
	public void generateUsers() {

		if (userRepository.count() > 0)
			return; // Skip if users already exist

		List<User> users = new ArrayList<>();

		for (int i = 1; i < 101; i++) {
			String email = "user" + i + "@example.com";

			// Create and save the basic User data.
			User user = new User();
			user.setEmail(email); // user1@example.com
			user.setUsername("user" + i); // user1
			user.setPassword(passwordEncoder.encode("password" + i)); // password1

			// Random select city and set latitude and longitude
			String city = CITIES.get(RANDOM.nextInt(CITIES.size()));
			double[] latLong = getLatLong(city);
			user.setCity(city);
			user.setLatitude(latLong[0]);
			user.setLongitude(latLong[1]);
			user.setBio("I am a " + getRandomInterests().get(0) + " living in " + city);

			// Random select 5 interests
			List<String> interests = getRandomInterests();
			user.setInterests(interests);

			users.add(user);
		}
		userRepository.saveAll(users);

		// Create connections between users
		generateConnections(users);
	}

	private double[] getLatLong(String city) {
		switch (city) {
			case "New York":
				return new double[] { 40.7128, -74.0060 };
			case "Los Angeles":
				return new double[] { 34.0522, -118.2437 };
			case "Chicago":
				return new double[] { 41.8781, -87.6298 };
			case "Houston":
				return new double[] { 29.7604, -95.3698 };
			case "Phoenix":
				return new double[] { 33.4484, -112.0740 };
			case "Philadelphia":
				return new double[] { 39.9526, -75.1652 };
			case "San Antonio":
				return new double[] { 29.4241, -98.4936 };
			case "San Diego":
				return new double[] { 32.7157, -117.1611 };
			case "Dallas":
				return new double[] { 32.7767, -96.7970 };
			case "San Jose":
				return new double[] { 37.3382, -121.8863 };
			default:
				return new double[] { 0.0, 0.0 };
		}
	}

	private List<String> getRandomInterests() {
		List<String> shuffledInterests = new ArrayList<>(INTERESTS);
		Collections.shuffle(shuffledInterests);
		return shuffledInterests.subList(0, 5);
	}

	private void generateConnections(List<User> users) {
		List<Connection> possibleConnections = new ArrayList<>();

		for (User user1 : users) {
			for (User user2 : users) {
				if (user1.getUserId() < user2.getUserId()) {
					int score = ScoreUtils.matchingScore(user1, user2);
					double distance = calculateDistance(user1, user2);

					Connection connection = new Connection();
					connection.setUser1(user1);
					connection.setUser2(user2);
					connection.setMatchingScore(score);
					connection.setDistance(distance);

					if (score == 0) {
						connection.setUser1Response(ResponseStatus.DECLINED);
						connection.setUser2Response(ResponseStatus.DECLINED);
						connection.setStatus(ConnectionStatus.REJECTED);
					} else {
						connection.setUser1Response(ResponseStatus.PENDING);
						connection.setUser2Response(ResponseStatus.PENDING);
						connection.setStatus(ConnectionStatus.WAITING);
					}
					possibleConnections.add(connection);
				}
			}
			connectionRepository.saveAll(possibleConnections);
		}
	}

	private double calculateDistance(User user1, User user2) {
		return GeoUtils.distanceInKm(user1.getLatitude(), user1.getLongitude(), user2.getLatitude(), user2.getLongitude());
	}
}
