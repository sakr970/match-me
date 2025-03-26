package dev.kood.match_me.service;

import java.util.List;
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
    // fetch connection where status is ACCEPTED from either side
    List<Connection> list1 = connectionRepository.findByUser1AndStatus(user, ConnectionStatus.CONNECTED);
    List<Connection> list2 = connectionRepository.findByUser2AndStatus(user, ConnectionStatus.CONNECTED);
    list1.addAll(list2);
    return list1;
  }

  public List<Connection> getPendingRecommendation(User user) {
    return connectionRepository.findByStatusAndUser(ConnectionStatus.WAITING, user);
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
    }
    return connectionRepository.save(connection);
  }
}
