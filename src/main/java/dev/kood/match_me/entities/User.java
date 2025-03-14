package dev.kood.match_me.entities;

import java.util.List;

import jakarta.persistence.*;

@Entity
@Table(name = "users")
public class User {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long userId;

	@Column(unique = true, nullable = false)
	private String email;

	@Column(unique = true, nullable = false)
	private String username;

	@Column(nullable = false)
	private String password;

	// Store lat/long for location
	private String city;
	private Double latitude;
	private Double longitude;

	@Column(length = 1024)
	private String bio;

	@ElementCollection
	private List<String> interests;

	// Indicates if the user has completed their profile (bio, interests, etc.)
	// private boolean profileComplete;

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

	public String getBio() {
		return bio;
	}

	public void setBio(String bio) {
		this.bio = bio;
	}

	public List<String> getInterests() {
		return interests;
	}

	public void setInterests(List<String> interests) {
		this.interests = interests;
	}
	/*
	 * public boolean isProfileComplete() {
	 * return profileComplete;
	 * }
	 * 
	 * public void setProfileComplete(boolean profileComplete) {
	 * this.profileComplete = profileComplete;
	 * }
	 */
}