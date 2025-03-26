package dev.kood.match_me.controller;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import dev.kood.match_me.configuration.JwtUtil;
import dev.kood.match_me.entities.Connection;
import dev.kood.match_me.entities.User;
import dev.kood.match_me.service.ConnectionService;
import dev.kood.match_me.service.RecommendationService;
import dev.kood.match_me.service.UserService;

@CrossOrigin(origins = "*")
@RestController
public class ConnectionController {
  @Autowired
  private UserService userService;

  @Autowired
  private ConnectionService connectionService;

  @Autowired
  private RecommendationService recommendationService;

  @Autowired
  private JwtUtil jwtUtil;

  private User getCurrentUser(String token) {
    String jwtToken = token.replace("Bearer ", "");
    String email = jwtUtil.extractEmail(jwtToken);
    return userService.getUserByEmail(email);
  }

  // GET /connections returns list of connected profiles (only id)
  @PostMapping("/connections")
  public ResponseEntity<List<String>> getConnections(@RequestHeader("Authorization") String token) {
    User currentUser = getCurrentUser(token);
    List<Connection> connections = connectionService.getUserConnections(currentUser);
    List<String> connUsernames = connections.stream()
        .map(c -> {
          if (c.getUser1().getUserId().equals(currentUser.getUserId())) {
            return c.getUser2().getUsername();
          } else {
            return c.getUser1().getUsername();
          }
        })
        .collect(Collectors.toList());
    return ResponseEntity.ok(connUsernames);
  }

  // POST endpoint to respond to recommendation
  @PostMapping("/connections/{connectionId}/respond")
  public ResponseEntity<Connection> responseToRecommendation(@RequestHeader("Authorization") String token,
      @PathVariable Long connectionId, @RequestParam boolean accepted) {
    User user = getCurrentUser(token);
    Connection target = connectionService.RespondToConnection(user, connectionId, accepted);
    if (target == null) {
      return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
    }
    return ResponseEntity.ok().build();
  }
}
