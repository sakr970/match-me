package dev.kood.match_me.entities;

import java.util.List;

//import dev.kood.match_me.configuration.StringListConverter;
import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
@Table(name = "users")
public class User {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long userId;

	private String email;
	private String username;
	private String password;

	// Store lat/long for location
	private String city;
	private Double latitude;
	private Double longitude;

	@Column(length = 1024)
	private String bio;

	// Exactly 5 interests stored in a single column as a comma-separated string.
	// @Convert(converter = StringListConverter.class)
	@Column(name = "interests")
	private List<String> interests;

	// Getters and setters
	public Long getUserId() {
		return userId;
	}

	public void setUserid(Long userId) {
		this.userId = userId;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public String getCity() {
		return city;
	}

	public void setCity(String city) {
		this.city = city;
	}

	public Double getLatitude() {
		return latitude;
	}

	public void setLatitude(Double latitude) {
		this.latitude = latitude;
	}

	public Double getLongitude() {
		return longitude;
	}

	public void setLongitude(Double longitude) {
		this.longitude = longitude;
	}

	public List<String> getInterests() {
		return interests;
	}

	public void setInterests(List<String> interests) {
		this.interests = interests;
	}
}