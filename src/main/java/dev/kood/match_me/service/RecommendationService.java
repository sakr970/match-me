package dev.kood.match_me.service;

import java.util.*;

import dev.kood.match_me.entities.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.stream.Collectors;

import dev.kood.match_me.DTO.RecommendationDTO;
import dev.kood.match_me.configuration.GeoUtils;
import dev.kood.match_me.repository.*;
import dev.kood.match_me.exception.*;

@Service
public class RecommendationService {
	@Autowired
	private UserRepository userRepository;

	@Autowired
	private ConnectionRepository connectionRepository;

	public List<RecommendationDTO> getRecommendations(Long currentUserId) {
		// Get current user's profile and intereest
		User currentUser = userRepository.findByUserId(currentUserId)
				.orElseThrow(() -> new ResourceNotFoundException("User not found"));

		List<User> allUsers = userRepository.findAll();
		List<RecommendationDTO> recommendations = new ArrayList<>();

		for (User other : allUsers) {
			if (other.getUserId().equals(currentUserId))
				continue;

			// Skip if there is already connection
			if (connectionRepository.findByUsers(currentUserId, other.getUserId()).isPresent()) {
				continue;
			}

			// check location
			if (currentUser.getLongitude() == null || currentUser.getLatitude() == null ||
					other.getLongitude() == null || other.getLatitude() == null) {
				continue;
			}

			double distance = GeoUtils.distanceInKm(currentUser.getLongitude(), currentUser.getLatitude(),
					other.getLongitude(), other.getLatitude());
			// Skip if distance is more than 100 km
			if (distance > 100) {
				continue;
			}

			// Compare interests
			List<String> currentInterests = currentUser.getInterests();
			List<String> otherInterests = other.getInterests();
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
