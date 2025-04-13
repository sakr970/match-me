package dev.kood.match_me.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import dev.kood.match_me.DTO.ConnectionDTO;
import dev.kood.match_me.DTO.UserDTO;
import dev.kood.match_me.configuration.JwtUtil;
import dev.kood.match_me.configuration.PictureConv;
import dev.kood.match_me.entities.Connection;
import dev.kood.match_me.entities.Connection.ResponseStatus;
import dev.kood.match_me.entities.User;
import dev.kood.match_me.service.*;

import java.util.*;
import java.util.stream.Collectors;

@CrossOrigin(origins = "*")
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
        List<ConnectionDTO> recommendations = connectionService.getPendingRecommendation(currentUser)
                .stream()
                .filter(c -> c.getMatchingScore() > 0 && c.getDistance() < userService.getRadius(currentUser))
                .sorted((c1, c2) -> {
                    int comp = Integer.compare(c2.getMatchingScore(), c1.getMatchingScore());
                    if (comp == 0)
                        comp = Double.compare(c1.getDistance(), c2.getDistance());
                    return comp;
                })
                .limit(5) // limit to 10 users only
                .map(c -> {
                    User recommendedUser = c.getUser1().getId().equals(currentUser.getId()) ? c.getUser2()
                            : c.getUser1();
                    String base64 = PictureConv.getProfilePictureBase64(recommendedUser.getProfilePicture());

                    return new ConnectionDTO(recommendedUser.getId(),
                            recommendedUser.getUsername(), base64);
                })
                .collect(Collectors.toList());
        return ResponseEntity.ok(recommendations);
    }

    // GET /outstanding connection returns list of connected profiles
    @GetMapping("/outstanding")
    public ResponseEntity<List<ConnectionDTO>> getOutstandRecommendation(@RequestHeader("Authorization") String token) {
        User currentUser = getCurrentUser(token);
        List<ConnectionDTO> connections = connectionService.getOutstandRecommendationForUser(currentUser)
                .stream()
                .map(c -> {
                    User connectedUser = c.getUser1().getId().equals(currentUser.getId()) ? c.getUser2()
                            : c.getUser1();
                    String base64 = PictureConv.getProfilePictureBase64(connectedUser.getProfilePicture());

                    return new ConnectionDTO(connectedUser.getId(),
                            connectedUser.getUsername(), base64);

                })
                .collect(Collectors.toList());
        return ResponseEntity.ok(connections);
    }

    // GET /connections returns list of connected profiles
    @GetMapping("/connections")
    public ResponseEntity<List<ConnectionDTO>> getConnections(@RequestHeader("Authorization") String token) {
        User currentUser = getCurrentUser(token);
        List<ConnectionDTO> connections = connectionService.getConnectionForUser(currentUser)
                .stream()
                .map(c -> {
                    User connectedUser = c.getUser1().getId().equals(currentUser.getId()) ? c.getUser2()
                            : c.getUser1();
                    String base64 = PictureConv.getProfilePictureBase64(connectedUser.getProfilePicture());

                    return new ConnectionDTO(connectedUser.getId(),
                            connectedUser.getUsername(), base64);

                })
                .collect(Collectors.toList());
        return ResponseEntity.ok(connections);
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
    /*
     * @GetMapping("/users/{id}/profile")
     * public ResponseEntity<UserDTO> viewProfile(@RequestHeader("Authorization")
     * String token,
     * 
     * @PathVariable Long id) {
     * User viewer = getCurrentUser(token);
     * User target = userService.getUserById(id);
     * 
     * if (!connectionService.canViewProfile(viewer, target)) {
     * return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
     * }
     * UserDTO dto = toDto(target);
     * return ResponseEntity.ok(dto);
     * }
     * 
     * private UserDTO toDto(User user) {
     * return new UserDTO(
     * user.getUsername(),
     * user.getEmail(),
     * user.getLikes(),
     * user.getProfilePicture(),
     * user.getBio(),
     * user.getCity());
     * }
     */
}