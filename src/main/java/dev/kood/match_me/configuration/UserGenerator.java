package dev.kood.match_me.configuration;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.*;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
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
@ConditionalOnProperty(value = "usergenerator.enabled", havingValue = "true", matchIfMissing = false)
@ConditionalOnProperty(value = "usergenerator.enabled", havingValue = "true", matchIfMissing = false)
public class UserGenerator {

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private ConnectionRepository connectionRepository;

	@Autowired
	private BCryptPasswordEncoder passwordEncoder;

	int userCount = 50; // Number of users to generate

	private static final List<String[]> INTERESTS = Arrays.asList(
			new String[] { "Pizza", "Sushi", "Burger", "Pasta" },
			new String[] { "Football", "Basketball", "Tennis", "Volleyball" },
			new String[] { "Action", "Comedy", "Drama", "Horror" },
			new String[] { "Pop", "Rock", "Jazz", "Electronic" },
			new String[] { "Dog", "Cat", "Horse", "Bird" },
			new String[] { "Beach", "Mountain", "City", "Desert" },
			new String[] { "Spring", "Summer", "Fall", "Winter" },
			new String[] { "Toyota", "Honda", "Ford", "Chevrolet" },
			new String[] { "Dog", "Cat", "Hamster", "Rabbit" },
			new String[] { "Coffee", "Tea", "Milk", "Water" });new String[]{"Pizza","Sushi","Burger","Pasta"},new String[]{"Football","Basketball","Tennis","Volleyball"},new String[]{"Action","Comedy","Drama","Horror"},new String[]{"Pop","Rock","Jazz","Electronic"},new String[]{"Dog","Cat","Horse","Bird"},new String[]{"Beach","Mountain","City","Desert"},new String[]{"Spring","Summer","Fall","Winter"},new String[]{"Toyota","Honda","Ford","Chevrolet"},new String[]{"Dog","Cat","Hamster","Rabbit"},new String[]{"Coffee","Tea","Milk","Water"});

	private static final List<String> CITIES = Arrays.asList(
			"Tallinn", "Tartu");

	private static final Random RANDOM = new Random();

	@PostConstruct
	public void generateUsers() {

		List<User> users = new ArrayList<>();

		for (int i = 1; i <= userCount; i++) {
		for (int i = 1; i <= userCount; i++) {
			String email = "user" + i + "@example.com";
			String username = "user" + i;
			String username = "user" + i;

			// Check if the user already exists
			if (userRepository.findByEmail(email).isPresent() || userRepository.findByUsername(username).isPresent()) {
				continue; // Skip if email already exists
			}

			// Check if the user already exists
			if (userRepository.findByEmail(email).isPresent() || userRepository.findByUsername(username).isPresent()) {
				continue; // Skip if email already exists
			}

			User user = new User();
			user.setEmail(email); // user1@example.com
			user.setUsername(username); // user1
			user.setUsername(username); // user1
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
			user.setLikes(interests);

			// Set random radius
			double[] radiusOptions = { 100, 200, 300, 400, 500, 600, 700, 800, 900, 1000 };
			double randomRadius = radiusOptions[RANDOM.nextInt(radiusOptions.length)];
			user.setRadius(randomRadius);

			// Set random profile picture
			user.setProfilePicture(copyRandomProfilePicture());

			// Set random radius
			double[] radiusOptions = { 100, 200, 300, 400, 500, 600, 700, 800, 900, 1000 };
			double randomRadius = radiusOptions[RANDOM.nextInt(radiusOptions.length)];
			user.setRadius(randomRadius);

			// Set random profile picture
			user.setProfilePicture(copyRandomProfilePicture());

			users.add(user);
		}
		userRepository.saveAll(users);

		// Create connections between users
		generateConnections(users);
	}

	private double[] getLatLong(String city) {
		switch (city) {
			case "Tallinn":
				return new double[] { 59.4381, 24.7369 };
			case "Tartu":
				return new double[] { 58.3806, 26.7251 };
			default:
				return new double[] { 0.0, 0.0 };
		}
	}

	private List<String> getRandomInterests() {
		List<String> selectedInterests = new ArrayList<>();
		List<String> selectedInterests = new ArrayList<>();

		for (String[] category : INTERESTS) {
			String selectedInterest = category[RANDOM.nextInt(category.length)];
			selectedInterests.add(selectedInterest);
		}
		for (String[] category : INTERESTS) {
			String selectedInterest = category[RANDOM.nextInt(category.length)];
			selectedInterests.add(selectedInterest);
		}

		return selectedInterests;
	}

	return selectedInterests;

	}

	private void generateConnections(List<User> users) {
		List<Connection> possibleConnections = new ArrayList<>();

		for (User user1 : users) {
			for (User user2 : users) {
				if (user1.getId() < user2.getId()) {
					int score = ScoreUtils.matchingScore(user1, user2);
					double distance = calculateDistance(user1, user2);

					Connection connection = new Connection();
					connection.setUser1(user1);
					connection.setUser2(user2);
					connection.setMatchingScore(score);
					connection.setDistance(distance);
					connection.setUser1Response(ResponseStatus.PENDING);
					connection.setUser2Response(ResponseStatus.PENDING);
					connection.setStatus(ConnectionStatus.WAITING);

					possibleConnections.add(connection);
				}
			}
			connectionRepository.saveAll(possibleConnections);
		}
	}

	private double calculateDistance(User user1, User user2) {
		return GeoUtils.distanceInKm(user1.getLatitude(), user1.getLongitude(), user2.getLatitude(), user2.getLongitude());
	}

	private String copyRandomProfilePicture() {
		String randomPicturesPath = "src/main/resources/static/random_pictures/";
		String savePath = "src/main/resources/static/profile_pictures/";

		File sourceDir = new File(randomPicturesPath);
		File[] imageFiles = sourceDir.listFiles((dir, name) -> name.toLowerCase().endsWith(".jpg"));

		// Pick random image
		File randomImage = imageFiles[new Random().nextInt(imageFiles.length)];
		String newFileName = UUID.randomUUID() + "_" + randomImage.getName();
		File targetFile = new File(savePath + newFileName);

		// Ensure target directory exists
		new File(savePath).mkdirs();

		try {
			targetFile.getParentFile().mkdirs();
			Files.copy(randomImage.toPath(), targetFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
			return newFileName;
		} catch (IOException e) {
			e.printStackTrace();
			return null;
		}
	}

	private String copyRandomProfilePicture() {
		String randomPicturesPath = "src/main/resources/static/random_pictures/";
		String savePath = "src/main/resources/static/profile_pictures/";

		File sourceDir = new File(randomPicturesPath);
		File[] imageFiles = sourceDir.listFiles((dir, name) -> name.toLowerCase().endsWith(".jpg"));

		// Pick random image
		File randomImage = imageFiles[new Random().nextInt(imageFiles.length)];
		String newFileName = UUID.randomUUID() + "_" + randomImage.getName();
		File targetFile = new File(savePath + newFileName);

		// Ensure target directory exists
		new File(savePath).mkdirs();

		try {
			targetFile.getParentFile().mkdirs();
			Files.copy(randomImage.toPath(), targetFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
			return newFileName;
		} catch (IOException e) {
			e.printStackTrace();
			return null;
		}
	}

}
