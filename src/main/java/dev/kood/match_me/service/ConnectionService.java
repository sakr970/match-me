package dev.kood.match_me.service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import dev.kood.match_me.DTO.ConnectionDTO;
import dev.kood.match_me.configuration.GeoUtils;
import dev.kood.match_me.configuration.ScoreUtils;
import dev.kood.match_me.entities.*;
import dev.kood.match_me.entities.Connection.ConnectionStatus;
import dev.kood.match_me.entities.Connection.ResponseStatus;
import dev.kood.match_me.repository.*;

@Service
public class ConnectionService {

  private final UserRepository userRepository;
  private final ConnectionRepository connectionRepository;
  private final ConversationService conversationService;

  public ConnectionService(UserRepository userRepository,
      ConnectionRepository connectionRepository,
      ConversationService conversationService) {
    this.userRepository = userRepository;
    this.connectionRepository = connectionRepository;
    this.conversationService = conversationService;
  }

  public Connection saveConnection(Connection connection) {
    return connectionRepository.save(connection);
  }

  public List<Connection> getConnectionForUser(User user) {
    return connectionRepository.findByStatusAndUser(ConnectionStatus.CONNECTED, user);
  }

  public List<ConnectionDTO> getConnectionsDTO(User user) {
    return getConnectionForUser(user)
        .stream()
        .map(c -> toDTO(user, c))
        .collect(Collectors.toList());
  }

  public List<Connection> getPendingRecommendation(User user) {
    double radius = user.getRadius() != null ? user.getRadius() : 4000.0;
    return connectionRepository.findByStatusAndUser(ConnectionStatus.WAITING, user)
        .stream()
        .filter(c -> 
            ((c.getUser1().getId().equals(user.getId()) &&
              c.getUser1Response() == ResponseStatus.PENDING &&
              c.getUser2Response() != ResponseStatus.ACCEPTED) ||
             (c.getUser2().getId().equals(user.getId()) &&
              c.getUser2Response() == ResponseStatus.PENDING &&
              c.getUser1Response() != ResponseStatus.ACCEPTED))
              &&
              c.getMatchingScore() > 0 && // Check if matching score is greater than 0
              c.getDistance() < radius) // Check if distance is less than radius
        .collect(Collectors.toList());
  }

  public List<ConnectionDTO> getRecommendationDTO(User currentUser) {
   return getPendingRecommendation(currentUser)
        .stream()
        .sorted((c1, c2) -> {
          User other1 = c1.getUser1().getId().equals(currentUser.getId()) ? c1.getUser2() : c1.getUser1();
          User other2 = c2.getUser1().getId().equals(currentUser.getId()) ? c2.getUser2() : c2.getUser1();

          //checking preferred likes first
          boolean other1HasTargetLike = hasPreferredLike(currentUser, other1);
          boolean other2HasTargetLike = hasPreferredLike(currentUser, other2);

          if (other1HasTargetLike && !other2HasTargetLike) return -1;
          if (!other1HasTargetLike && other2HasTargetLike) return 1;

          //if both or neither have the target like in their likes, sorting by matching score and distance

          int comp = Integer.compare(c2.getMatchingScore(), c1.getMatchingScore());
          if (comp == 0)
            comp = Double.compare(c1.getDistance(), c2.getDistance());
          return comp;
        })
        .limit(10) // limit to 10 users only
        .map(c -> toDTO(currentUser, c))
        .collect(Collectors.toList());
  }

  private boolean hasPreferredLike(User currentUser, User otherUser) {
    if (currentUser.getTargetLike() == null || currentUser.getTargetLike().isEmpty()) {
      return false;
    }

    return otherUser.getLikes() != null && otherUser.getLikes().contains(currentUser.getTargetLike());
  }

  public List<Connection> getOutstandRecommendationForUser(User user) {
    return connectionRepository.findByStatusAndUser(ConnectionStatus.WAITING, user)
        .stream()
        .filter(c -> (c.getUser1().getId().equals(user.getId()) &&
            c.getUser1Response() == ResponseStatus.PENDING &&
            c.getUser2Response() == ResponseStatus.ACCEPTED)
            ||
            (c.getUser2().getId().equals(user.getId()) &&
                c.getUser2Response() == ResponseStatus.PENDING) &&
                c.getUser1Response() == ResponseStatus.ACCEPTED)
        .collect(Collectors.toList());
  }

  public List<ConnectionDTO> getOutstandingDTO(User currentUser) {
    return getOutstandRecommendationForUser(currentUser)
        .stream()
        .map(c -> toDTO(currentUser, c))
        .collect(Collectors.toList());
  }

  // Update user response on recommendation
  public Connection updateResponse(Connection connection, Long userId, ResponseStatus status) {
    if (connection.getUser1().getId().equals(userId)) {
      connection.setUser1Response(status);
    } else if (connection.getUser2().getId().equals(userId)) {
      connection.setUser2Response(status);
    }
    // Evaluate connection status if both accepted or declined
    if (connection.getUser1Response() == ResponseStatus.ACCEPTED
        && connection.getUser2Response() == ResponseStatus.ACCEPTED) {
      connection.setStatus(ConnectionStatus.CONNECTED);
      conversationService.createConversation(connection.getUser1(), connection.getUser2()); // Create a chat
                                                                                            // conversation once both
                                                                                            // users accept and
                                                                                            // ConnectionStatus is
                                                                                            // accepted
    } else if (connection.getUser1Response() == ResponseStatus.DECLINED
        || connection.getUser2Response() == ResponseStatus.DECLINED) {
      connection.setStatus(ConnectionStatus.REJECTED);
      conversationService.deleteConversation(
        connection.getUser1().getId(),
        connection.getUser2().getId());
    } else {
      connection.setStatus(ConnectionStatus.WAITING);
    }
    return connectionRepository.save(connection);
  }

  @Async
  public void generateRecommendations(User user) {
    List<User> allUsers = userRepository.findAll();
    for (User other : allUsers) {
      if (other.getId() == user.getId()) {
        continue; // Skip self
      }

      // Check for existing connection (in either direction)
      Optional<Connection> optionalConnection = connectionRepository
          .findByUser1AndUser2(user, other)
          .or(() -> connectionRepository.findByUser1AndUser2(other, user));

      // Calculate matching score
      int score = ScoreUtils.matchingScore(user, other);

      // Calculate distance
      double distance = GeoUtils.distanceInKm(
          user.getLatitude(),
          user.getLongitude(),
          other.getLatitude(),
          other.getLongitude());

      if (optionalConnection.isPresent()) {
        Connection existing = optionalConnection.get();
        existing.setMatchingScore(score);
        existing.setDistance(distance);
        connectionRepository.save(existing);
      } else {
        Connection connection = new Connection();
        if (user.getId() < other.getId()) {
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
  }

  public Optional<Connection> getConnection(User user, User other) {
    return connectionRepository.findByUser1AndUser2(user, other);
  }

  public boolean canViewUser(User user, Long otherId) {
    return Stream.concat(
        Stream.concat(
            getPendingRecommendation(
                user).stream(),
            getOutstandRecommendationForUser(
                user).stream()),
        getConnectionForUser(
            user).stream())
        .anyMatch(c -> c.getUser1().getId().equals(otherId)
            || c.getUser2().getId().equals(otherId));
  }

  private ConnectionDTO toDTO(User user, Connection connection) {
    User other = connection.getUser1().getId().equals(user.getId())
        ? connection.getUser2()
        : connection.getUser1();

    return new ConnectionDTO(other.getId());
  }
}