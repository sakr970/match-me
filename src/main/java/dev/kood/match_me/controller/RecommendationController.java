package dev.kood.match_me.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import dev.kood.match_me.configuration.JwtUtil;
import dev.kood.match_me.entities.Connection;
import dev.kood.match_me.entities.User;
import dev.kood.match_me.service.RecommendationService;
import dev.kood.match_me.service.UserService;

import java.util.*;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/recommendations")
public class RecommendationController {
    @Autowired
    private RecommendationService recommendationService;

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtil jwtUtil;

    public RecommendationController(RecommendationService recommendationService,
            UserService userService,
            JwtUtil jwtUtil) {
        this.recommendationService = recommendationService;
        this.userService = userService;
        this.jwtUtil = jwtUtil;
    }

    private User getCurrentUser(String token) {
        String jwtToken = token.replace("Bearer ", "");
        String email = jwtUtil.extractEmail(jwtToken);
        return userService.getUserByEmail(email);
    }

    @GetMapping
    public List<Map<String, Object>> getRecommendations(@RequestHeader("Authorization") String token) {
        User currentUser = getCurrentUser(token);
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

    @PostMapping("/connections/{connectionId}")
    public String respondToConnection(@RequestHeader("Authorization") String token, @PathVariable Long connectionId,
            @RequestParam boolean accept) {
        User currentUser = getCurrentUser(token);
        recommendationService.respondToConnection(currentUser, connectionId, accept);
        return "Response recorded";
    }

}