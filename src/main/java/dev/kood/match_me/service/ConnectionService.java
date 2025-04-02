package dev.kood.match_me.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import dev.kood.match_me.entities.*;
import dev.kood.match_me.entities.Connection.ConnectionStatus;
import dev.kood.match_me.entities.Connection.ResponseStatus;
import dev.kood.match_me.repository.*;

@Service
public class ConnectionService {
  @Autowired
  private ConnectionRepository connectionRepository;

  public Connection saveConnection(Connection connection) {
    return connectionRepository.save(connection);
  }

  public List<Connection> getConnectionForUser(User user) {
    return connectionRepository.findByStatusAndUser(ConnectionStatus.CONNECTED, user);
  }

  public List<Connection> getPendingRecommendation(User user) {
    return connectionRepository.findByStatusAndUser(ConnectionStatus.WAITING, user)
        .stream()
        .filter(c -> (c.getUser1().getUserId().equals(user.getUserId()) &&
            c.getUser1Response() == ResponseStatus.PENDING)
            ||
            (c.getUser2().getUserId().equals(user.getUserId()) &&
                c.getUser2Response() == ResponseStatus.PENDING))
        .collect(Collectors.toList());
  }

  public List<Connection> getOutstandRecommendationForUser(User user) {
    return connectionRepository.findByStatusAndUser(ConnectionStatus.WAITING, user)
        .stream()
        .filter(c -> (c.getUser1().getUserId().equals(user.getUserId()) &&
            c.getUser1Response() == ResponseStatus.PENDING &&
            c.getUser2Response() == ResponseStatus.ACCEPTED)
            ||
            (c.getUser2().getUserId().equals(user.getUserId()) &&
                c.getUser2Response() == ResponseStatus.PENDING) &&
                c.getUser1Response() == ResponseStatus.ACCEPTED)
        .collect(Collectors.toList());
  }

  // Update user response on recommendation
  public Connection updateResponse(Connection connection, Long userId, ResponseStatus status) {
    if (connection.getUser1().getUserId().equals(userId)) {
      connection.setUser1Response(status);
    } else if (connection.getUser2().getUserId().equals(userId)) {
      connection.setUser2Response(status);
    }
    // Evaluate connection status if both accepted or declined
    if (connection.getUser1Response() == ResponseStatus.ACCEPTED
        && connection.getUser2Response() == ResponseStatus.ACCEPTED) {
      connection.setStatus(ConnectionStatus.CONNECTED);
    } else if (connection.getUser1Response() == ResponseStatus.DECLINED
        || connection.getUser2Response() == ResponseStatus.DECLINED) {
      connection.setStatus(ConnectionStatus.REJECTED);
    } else {
      connection.setStatus(ConnectionStatus.WAITING);
    }
    return connectionRepository.save(connection);
  }
}
