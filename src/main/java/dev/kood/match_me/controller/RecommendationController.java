package dev.kood.match_me.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import dev.kood.match_me.entities.Connection;
import dev.kood.match_me.entities.User;
import dev.kood.match_me.repository.UserRepository;
import dev.kood.match_me.service.RecommendationService;
import java.util.*;

@RestController
public class RecommendationController {
    @Autowired
    private RecommendationService recommendationService;

    @Autowired
    private UserRepository userRepository;

    private User getCurrentUser() {
        Long currentUserId = 1L; // Replace with the actual current user ID
        return userRepository.findById(currentUserId).orElseThrow(() -> new RuntimeException("User not found"));
    }

    @GetMapping("/recommendations")
    public List<Map<String, Object>> getRecommendations() {
        User currentUser = getCurrentUser();
        List<Connection> recommendations = recommendationService.getRecommendations(currentUser);

        List<Map<String, Object>> response = new ArrayList<>();
        for (Connection connection : recommendations) {
            Map<String, Object> connectionMap = new HashMap<>();
            connectionMap.put("connectionId", connection.getId());
            User recommendedUser = connection.getUser1().getUserId().equals(currentUser.getUserId())
                    ? connection.getUser2()
                    : connection.getUser1();
            connectionMap.put("recommendedUser", recommendedUser.getUserId());
            connectionMap.put("recommendedUsername", recommendedUser.getUsername());
            response.add(connectionMap);
        }
        return response;
    }

    @PostMapping("/connections/{connectionId}/response")
    public String respondToConnection(@PathVariable Long connectionId, @RequestParam boolean accept) {
        User currentUser = getCurrentUser();
        recommendationService.respondToConnection(currentUser, connectionId, accept);
        return "Response recorded";
    }

}