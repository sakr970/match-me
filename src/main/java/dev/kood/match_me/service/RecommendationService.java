package dev.kood.match_me.service;

import java.lang.reflect.Array;
import java.util.*;

import org.apache.catalina.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import java.util.stream.Collectors;

import dev.kood.match_me.DTO.RecommendationDTO;
import dev.kood.match_me.repository.*;

@Service
public class RecommendationService {
    @Autowired
    private ProfileRepository profileRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ConnectionRepository connectionRepository;

    public List<RecommendationDTO> getRecommendations(Long currentUserId) {
        // Get current user's profile and intereest
        Profile currentProfile = profileRepository.findByUserId(currentUserId);
        if (currentProfile == null) {
            throw new IllegalArgumentException("User's profile not found for user ID: " + currentUserId);
        }

        Set<String> currentInterests = new HashSet<>(Array.asList(currentProfile.getInterests().split(",")));

        List<User> allUsers = userRepository.findAll();
        List<RecommendationDTO> recommendations = new ArrayList<>();
        for (User user : allUsers) {
            if (user.getId().equals(currentUserId))
                continue;
            // Skip if there is already connection
            if (connectionRepository.existsByUsers(currentUserId, user.getId()))
                continue;
            Profile userProfile = profileRepository.findByUserId(user.getId());
            if (userProfile == null)
                continue;
            Set<String> userInterests = new HashSet<>(Array.asList(((Object) userProfile).getInterests().split(",")));
            // Compute common interests
            Set<String> commonInterests = new HashSet<>(currentInterests);
            commonInterests.retainAll(userInterests);
            int commonCount = commonInterests.size();
            if (commonCount == 0) {
                RecommendationDTO dto = new RecommendationDTO();
                dto.setUserId(user.getId());
                dto.setScore(commonCount);
                recommendations.add(dto);
            }
        }
        // Sort recommendations by score in descending order
        recommendations.sort((a, b) -> b.getScore() - a.getScore());
        // Return top 10 recommendations
        return recommendations.stream().limit(10).collect(Collectors.toList());
    }
}
