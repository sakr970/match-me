package dev.kood.match_me.service;

import java.util.*;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import dev.kood.match_me.DTO.ConnectionDTO;
import dev.kood.match_me.configuration.GeoUtils;
import dev.kood.match_me.entities.*;
import dev.kood.match_me.exception.ResourceNotFoundException;
import dev.kood.match_me.repository.*;

@Service
public class ConnectionService {
  @Autowired
  private UserRepository userRepository;

  @Autowired
  private ConnectionRepository connectionRepository;

  // Get recommendations for current user
  public List<ConnectionDTO> getRecommendations(Long currentUserId) {
    // Retrieve current user
    User currentUser = userRepository.findById(currentUserId)
        .orElseThrow(() -> new ResourceNotFoundException("User not found"));

    List<User> allUsers = userRepository.findAll();
    List<ConnectionDTO> recommendations = new ArrayList<>();

    for (User other : allUsers) {
      if (other.getUserId().equals(currentUserId)) {
        continue;
      }

      // Skip if connection is recorded (accept or decline)
      if (connectionRepository.findByUsers(currentUserId, other.getUserId()).isPresent()) {
        continue;
      }

      // Check that both users have location information
      if (currentUser.getLatitude() == null || currentUser.getLongitude() == null
          || other.getLatitude() == null || other.getLongitude() == null) {
        continue;
      }

      // Calculate distance between users
      double distance = GeoUtils.distanceInKm(
          currentUser.getLatitude(), currentUser.getLongitude(),
          other.getLatitude(), other.getLongitude());
      if (distance > 10) {
        continue;
      }

      // Compare interests
      List<String> currentUserInterests = currentUser.getInterests();
      List<String> otherUserInterests = other.getInterests();
      int matchCount = 0;
      for (String interest : currentUserInterests) {
        if (otherUserInterests.contains(interest)) {
          matchCount++;
        }
      }
      if (matchCount == 0) {
        continue;
      }

      // Build connectionDTO
      ConnectionDTO dto = new ConnectionDTO();
      dto.setUserId(other.getUserId());
      dto.setScore(matchCount);
      dto.setDistance(distance);
      recommendations.add(dto);

      // Save connection to repository
      Connection connection = new Connection();
      connection.setUser1(currentUser);
      connection.setUser2(other);
      connection.setStatus("PENDING");
      connectionRepository.save(connection);
    }

    // Sort recommendations by score
    recommendations.sort((a, b) -> {
      int scoreCompare = Integer.compare(b.getScore(), a.getScore());
      if (scoreCompare == 0)
        return Double.compare(a.getDistance(), b.getDistance());
      return scoreCompare;
    });
    // Return top 10 recommendations
    return recommendations.stream().limit(10).collect(Collectors.toList());
  }

  // When recommendations is accepted
  public void acceptRecommendations(Long currentUserId, Long otherUserId) {
    Connection connection = connectionRepository.findByUsers(currentUserId, otherUserId)
        .orElseGet(() -> {
          Connection c = new Connection();
          User user1 = userRepository.findById(currentUserId)
              .orElseThrow(() -> new ResourceNotFoundException("User 1 not found"));
          User user2 = userRepository.findById(otherUserId)
              .orElseThrow(() -> new ResourceNotFoundException("User 2 not found"));
          c.setUser1(user1);
          c.setUser2(user2);
          return c;
        });

    // If already finilized
    if ("DECLINED".equals(connection.getStatus()) || "ACCEPTED".equals(connection.getStatus())) {
      return;
    }

    // Mark accepted for currenly user
    if (connection.getUser1().getUserId().equals(currentUserId)) {
      connection.setUser1Accept(true);
    } else {
      connection.setUser2Accept(true);
    }

    // If both accepted, mark as accepted
    if (connection.getUser1Accept() && connection.getUser2Accept()) {
      connection.setStatus("ACCEPTED");
    } else {
      connection.setStatus("PENDING");
    }

    // Save connection status
    connectionRepository.save(connection);
  }

  // when recommendations is declined
  public void declineRecommendations(Long currentUserId, Long otherUserId) {
    Connection connection = connectionRepository.findByUsers(currentUserId, otherUserId)
        .orElseGet(() -> {
          Connection c = new Connection();
          User user1 = userRepository.findById(currentUserId)
              .orElseThrow(() -> new ResourceNotFoundException("User 1 not found"));
          User user2 = userRepository.findById(otherUserId)
              .orElseThrow(() -> new ResourceNotFoundException("User 2 not found"));
          c.setUser1(user1);
          c.setUser2(user2);
          return c;
        });
    connection.setUser1Accept(false);
    connection.setUser2Accept(false);
    connection.setStatus("DECLINED");
    connectionRepository.save(connection);

  }
}
