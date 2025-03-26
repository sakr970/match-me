package dev.kood.match_me.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import dev.kood.match_me.configuration.GeoUtils;
import dev.kood.match_me.configuration.ScoreUtils;
import dev.kood.match_me.entities.Connection;
import dev.kood.match_me.entities.Connection.ConnectionStatus;
import dev.kood.match_me.entities.Connection.ResponseStatus;
import dev.kood.match_me.entities.User;
import dev.kood.match_me.repository.ConnectionRepository;
import dev.kood.match_me.repository.UserRepository;

@Service
public class RecommendationService {

  @Autowired
  private UserRepository userRepository;

  @Autowired
  private ConnectionRepository connectionRepository;

  @Transactional
  public void generateRecommendations(User user) {
    List<User> allUsers = userRepository.findAll();
    for (User other : allUsers) {
      if (other.getUserId().equals(user.getUserId())) {
        continue;
      }

      Connection existing = connectionRepository.findByUser1AndUser2(user, other)
          .orElse(connectionRepository.findByUser1AndUser2(other, user).orElse(null));
      if (existing != null && !existing.getStatus().equals(ConnectionStatus.WAITING)) {
        continue;
      }

      // Calculate matching score
      int score = ScoreUtils.matchingScore(user, other);

      // Calculate distance
      double distance = GeoUtils.distanceInKm(
          user.getLatitude(),
          user.getLongitude(),
          other.getLatitude(),
          other.getLatitude());

      Connection connection = new Connection();
      if (user.getUserId() < other.getUserId()) {
        connection.setUser1(user);
        connection.setUser2(other);
      } else {
        connection.setUser1(other);
        connection.setUser2(user);
      }
      connection.setUser1Response(ResponseStatus.PENDING);
      connection.setUser2Response(ResponseStatus.PENDING);
      connection.setMatchingScore(score);
      connection.setDistance(distance);
      connection.setStatus(ConnectionStatus.WAITING);
      connectionRepository.save(connection);
    }
  }

  public List<Connection> getPendingRecommendation(User user) {
    return connectionRepository.findByStatusAndUser(ConnectionStatus.WAITING, user);
  }
}
