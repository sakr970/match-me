package dev.kood.match_me.service;

import java.util.ArrayList;
import java.util.Comparator;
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
import dev.kood.match_me.graphql.resolver.SubscriptionResolver;
import dev.kood.match_me.repository.*;

@Service
public class ConnectionService {

  private final UserRepository userRepository;
  private final ConnectionRepository connectionRepository;
  private final ConversationService conversationService;
  private final SubscriptionResolver subscriptionResolver;

  public ConnectionService(UserRepository userRepository,
      ConnectionRepository connectionRepository,
      ConversationService conversationService,
      SubscriptionResolver subscriptionResolver) {
    this.userRepository = userRepository;
    this.connectionRepository = connectionRepository;
    this.conversationService = conversationService;
    this.subscriptionResolver = subscriptionResolver;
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
        .filter(c -> ((c.getUser1().getId().equals(user.getId()) &&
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
    List<Connection> connections = getPendingRecommendation(currentUser);

    // seperating into two groups
    List<Connection> withTargetLike = new ArrayList<>();
    List<Connection> withoutTargetLike = new ArrayList<>();

    for (Connection connection : connections) {
      User otherUser = connection.getUser1().getId().equals(currentUser.getId())
          ? connection.getUser2()
          : connection.getUser1();

      if (hasPreferredLike(currentUser, otherUser)) {
        withTargetLike.add(connection);
      } else {
        withoutTargetLike.add(connection);
      }
    }

    // sorting each group by matching score and then distance
    Comparator<Connection> scoreComparator = (c1, c2) -> {
      int comp = Integer.compare(c2.getMatchingScore(), c1.getMatchingScore());
      if (comp == 0) {
        comp = Double.compare(c1.getDistance(), c2.getDistance());
      }
      return comp;
    };

    withTargetLike.sort(scoreComparator);
    withoutTargetLike.sort(scoreComparator);

    // combining the lists with preferred matches first and then the others
    List<Connection> sortedConnections = new ArrayList<>(withTargetLike);
    sortedConnections.addAll(withoutTargetLike);

    // converting to DTO and limit
    return sortedConnections.stream()
        .limit(5)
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
                c.getUser2Response() == ResponseStatus.PENDING &&
                c.getUser1Response() == ResponseStatus.ACCEPTED))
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
      // Create a chat conversation once ConnectionStatus is accepted
      conversationService.createConversation(connection.getUser1(), connection.getUser2());
      // Notify subscribers about the new connection
      subscriptionResolver.publishConnectionStatusChanged(
          connection.getUser1().getId(), "CONNECTED");
    } else if (connection.getUser1Response() == ResponseStatus.DECLINED
        || connection.getUser2Response() == ResponseStatus.DECLINED) {
      connection.setStatus(ConnectionStatus.REJECTED);
      conversationService.deleteConversation(
          connection.getUser1().getId(),
          connection.getUser2().getId());
      // Notify subscribers about the rejected connection
      subscriptionResolver.publishConnectionStatusChanged(
          connection.getUser1().getId(), "REJECTED");
    } else {
      connection.setStatus(ConnectionStatus.WAITING);
      // Notify subscribers about the pending response
      subscriptionResolver.publishConnectionStatusChanged(
          connection.getUser1().getId(), "PENDING");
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
      double distance = 0;
      if (user.getLatitude() != null && user.getLongitude() != null && other.getLatitude() != null
          && other.getLongitude() != null) {
        distance = GeoUtils.distanceInKm(
            user.getLatitude(),
            user.getLongitude(),
            other.getLatitude(),
            other.getLongitude());
      } else {
        distance = 10000.0; // treat as very far away if coordinates are missing
      }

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