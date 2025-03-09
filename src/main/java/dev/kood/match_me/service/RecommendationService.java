package dev.kood.match_me.service;

import java.util.*;

import dev.kood.match_me.entities.Profile;
import dev.kood.match_me.entities.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.stream.Collectors;

import dev.kood.match_me.DTO.RecommendationDTO;
import dev.kood.match_me.repository.*;
import dev.kood.match_me.util.GeoUtils;
import dev.kood.match_me.exception.*;

@Service
public class RecommendationService {
	@Autowired
	private UserRepository userRepository;

	@Autowired
	private ProfileRepository profileRepository;

	@Autowired
	private ConnectionRepository connectionRepository;

	public List<RecommendationDTO> getRecommendations(Long currentUserId) {
		// Get current user's profile and intereest
		User currentUser = userRepository.findByUserId(currentUserId)
				.orElseThrow(() -> new ResourceNotFoundException("User not found"));

		Profile currentProfile = profileRepository.findByUser_UserId(currentUserId)
				.orElseThrow(() -> new ResourceNotFoundException("Profile not found"));

		List<User> allUsers = userRepository.findAll();
		List<RecommendationDTO> recommendations = new ArrayList<>();

		for (User other : allUsers) {
			if (other.getUserId().equals(currentUserId))
				continue;

			// Skip if there is already connection
			if (connectionRepository.findByUsers(currentUserId, other.getUserId()).isPresent()) {
				continue;
			}

			Profile otherProfile = profileRepository.findByUser_UserId(other.getUserId())
					.orElseThrow(() -> new ResourceNotFoundException("Profile not found"));

			// check location
			if (currentProfile.getLongitude() == null || currentProfile.getLatitude() == null ||
					otherProfile.getLongitude() == null || otherProfile.getLatitude() == null) {
				continue;
			}

			double distance = GeoUtils.distanceInKm(currentProfile.getLongitude(), currentProfile.getLatitude(),
					otherProfile.getLongitude(), otherProfile.getLatitude());
			// Skip if distance is more than 100 km
			if (distance > 100.0) {
				continue;
			}

			// Compare interests
			List<String> currentInterests = currentProfile.getInterests();
			List<String> otherInterests = currentProfile.getInterests();
			int matchCount = 0;
			for (String interest : currentInterests) {
				if (otherInterests.contains(interest)) {
					matchCount++;
				}
			}
			if (matchCount == 0) {
				continue;
			}

			// Build recommendation DTO
			RecommendationDTO dto = new RecommendationDTO();
			dto.setUserId(other.getUserId());
			dto.setScore(matchCount);
			dto.setDistance(distance);
			recommendations.add(dto);
		}

		// Sort recommendations by score in descending order
		recommendations.sort((a, b) -> {
			int scoreCompare = Integer.compare(b.getScore(), a.getScore());
			if (scoreCompare == 0) {
				return Double.compare(a.getDistance(), b.getDistance());
			}
			return scoreCompare;
		});

		// Limit to top 10 recommendations
		return recommendations.stream().limit(10).collect(Collectors.toList());
	}
}
