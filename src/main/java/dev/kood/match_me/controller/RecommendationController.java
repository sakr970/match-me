package dev.kood.match_me.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import dev.kood.match_me.configuration.JwtUtil;
import dev.kood.match_me.entities.Connection;
import dev.kood.match_me.entities.Connection.ResponseStatus;
import dev.kood.match_me.entities.User;
import dev.kood.match_me.service.*;

import java.util.*;
import java.util.stream.Collectors;

@CrossOrigin(origins = "*")
@RestController
public class RecommendationController {
    @Autowired
    private UserService userService;

    @Autowired
    private ConnectionService connectionService;

    @Autowired
    private JwtUtil jwtUtil;

    private User getCurrentUser(String token) {
        String jwtToken = token.replace("Bearer ", "");
        String email = jwtUtil.extractEmail(jwtToken);
        return userService.getUserByEmail(email);
    }

    // GET /recommendations returns max 10 recommendations (only id)
    @GetMapping("/recommendations")
    public ResponseEntity<List<Map<String, Object>>> getRecommendations(@RequestHeader("Authorization") String token) {
        User currentUser = getCurrentUser(token);
        List<Connection> pending = connectionService.getPendingRecommendation(currentUser);
        List<Map<String, Object>> recommendations = pending.stream()
                .sorted((c1, c2) -> {
                    // sort by matching score (desc) then by distance (asc)
                    int comp = Integer.compare(c2.getMatchingScore(), c1.getMatchingScore());
                    if (comp == 0)
                        comp = Double.compare(c1.getDistance(), c2.getDistance());
                    return comp;
                })
                .map(c -> {
                    // Create a map with userId and username
                    Map<String, Object> userMap = new HashMap<>();
                    if (c.getUser1().getUserId().equals(currentUser.getUserId())) {
                        userMap.put("userId", c.getUser2().getUserId());
                        userMap.put("username", c.getUser2().getUsername());
                    } else {
                        userMap.put("userId", c.getUser1().getUserId());
                        userMap.put("username", c.getUser1().getUsername());
                    }
                    return userMap;
                })
                .limit(10) // limit to 10 users only
                .collect(Collectors.toList());
        return ResponseEntity.ok(recommendations);
    }

    // GET /connections returns list of connected profiles (only id)
    @GetMapping("/connections")
    public ResponseEntity<List<Map<String, Object>>> getConnections(@RequestHeader("Authorization") String token) {
        User currentUser = getCurrentUser(token);
        List<Connection> connections = connectionService.getConnectionForUser(currentUser);
        List<Map<String, Object>> connectionList = connections.stream()
                .map(c -> {
                    // Create a map with userId and username
                    Map<String, Object> userMap = new HashMap<>();
                    if (c.getUser1().getUserId().equals(currentUser.getUserId())) {
                        userMap.put("userId", c.getUser2().getUserId());
                        userMap.put("username", c.getUser2().getUsername());
                    } else {
                        userMap.put("userId", c.getUser1().getUserId());
                        userMap.put("username", c.getUser1().getUsername());
                    }
                    return userMap;
                })
                .collect(Collectors.toList());
        return ResponseEntity.ok(connectionList);
    }

    // POST endpoint to respond to recommendation
    @PostMapping("/connections/respond")
    public ResponseEntity<Map<String, Object>> responseToRecommendation(@RequestHeader("Authorization") String token,
            @RequestParam Long otherUserId, @RequestParam String response) {
        User user = getCurrentUser(token);
        ResponseStatus status;
        try {
            status = ResponseStatus.valueOf(response.toUpperCase());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "Invalid response value"));
        }
        List<Connection> pending = connectionService.getPendingRecommendation(user);
        Connection target = pending.stream().filter(c -> (c.getUser1().getUserId().equals(user.getUserId())
                && c.getUser2().getUserId().equals(otherUserId)) ||
                (c.getUser2().getUserId().equals(user.getUserId()) && c.getUser1().getUserId().equals(otherUserId)))
                .findFirst().orElse(null);
        if (target == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Connection not found"));
        }
        Connection updated = connectionService.updateResponse(target, user.getUserId(), status);
        // Response object
        Map<String, Object> responseBody = new HashMap<>();
        responseBody.put("message", "Response recorded successfully");
        responseBody.put("connectionStatus", updated.getStatus().toString());

        return ResponseEntity.ok(responseBody);
    }

}