package dev.kood.match_me.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import dev.kood.match_me.DTO.ConnectionDTO;
import dev.kood.match_me.configuration.JwtUtil;
import dev.kood.match_me.configuration.PictureConv;
import dev.kood.match_me.entities.Connection;
import dev.kood.match_me.entities.Connection.ResponseStatus;
import dev.kood.match_me.entities.User;
import dev.kood.match_me.service.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
public class ConnectionController {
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

    // GET /recommendations returns max 10 recommendations
    @GetMapping("/recommendations")
    public ResponseEntity<List<ConnectionDTO>> getRecommendations(@RequestHeader("Authorization") String token) {
        User currentUser = getCurrentUser(token);
        return ResponseEntity.ok(connectionService.getRecommendationDTO(currentUser));
    }

    // GET /outstanding connection returns list of connected profiles
    @GetMapping("/outstanding")
    public ResponseEntity<List<ConnectionDTO>> getOutstandRecommendation(@RequestHeader("Authorization") String token) {
        User currentUser = getCurrentUser(token);
        return ResponseEntity.ok(connectionService.getOutstandingDTO(currentUser));
    }

    // GET /connections returns list of connected profiles
    @GetMapping("/connections")
    public ResponseEntity<List<ConnectionDTO>> getConnections(@RequestHeader("Authorization") String token) {
        User currentUser = getCurrentUser(token);
        return ResponseEntity.ok(connectionService.getConnectionsDTO(currentUser));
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
        List<Connection> pending = new ArrayList<>();
        pending.addAll(connectionService.getPendingRecommendation(user));
        pending.addAll(connectionService.getOutstandRecommendationForUser(user));
        Connection target = pending.stream().filter(c -> (c.getUser1().getId().equals(user.getId())
                && c.getUser2().getId().equals(otherUserId)) ||
                (c.getUser2().getId().equals(user.getId()) && c.getUser1().getId().equals(otherUserId)))
                .findFirst().orElse(null);
        if (target == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Connection not found"));
        }
        Connection updated = connectionService.updateResponse(target, user.getId(), status);
        // Response object
        Map<String, Object> responseBody = new HashMap<>();
        responseBody.put("message", "Response recorded successfully");
        responseBody.put("connectionStatus", updated.getStatus().toString());

        return ResponseEntity.ok(responseBody);
    }

    @PostMapping("/connections/disconnect")
    public ResponseEntity<Map<String, Object>> disconnect(@RequestHeader("Authorization") String token,
            @RequestParam Long otherUserId) {
        User user = getCurrentUser(token);
        User other = userService.getUserById(otherUserId);
        Optional<Connection> connectionOpt = connectionService.getConnection(user, other);
        if (connectionOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Connection not found"));
        }
        Connection connection = connectionOpt.get();
        if (connection.getStatus() != Connection.ConnectionStatus.CONNECTED) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "Cannot disconnect a non-connected user"));
        }

        connectionService.updateResponse(connection, user.getId(), ResponseStatus.DECLINED);
        return ResponseEntity.ok(Map.of("message", "Disconnected successfully"));
    }
}