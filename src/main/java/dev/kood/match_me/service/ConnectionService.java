package dev.kood.match_me.service;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import dev.kood.match_me.entities.*;
import dev.kood.match_me.entities.Connection.ConnectionStatus;
import dev.kood.match_me.repository.*;

@Service
public class ConnectionService {
  @Autowired
  private ConnectionRepository connectionRepository;

  public Connection savConnection(Connection connection) {
    return connectionRepository.save(connection);
  }

  public List<Connection> getConnectionForUser(User user) {
    // fetch connection where status is ACCEPTED from either side
    List<Connection> list1 = connectionRepository.findByUser1AndStatus(user, ConnectionStatus.ACCEPTED);
    List<Connection> list2 = connectionRepository.findByUser2AndStatus(user, ConnectionStatus.ACCEPTED);
    list1.addAll(list2);
    return list1;
  }

  public List<Connection> getPendingRecommendation(User user) {
    return connectionRepository.findByStatusAndUser(ConnectionStatus.PENDING, user);
  }

  // Update user response on recommendation
  public Connection updateResponse(Connection connection, Long userId, ConnectionStatus status) {
    if (connection.getUser1().getUserId().equals(userId)) {
      connection.setUser1Response(status);
    } else if (connection.getUser2().getUserId().equals(userId)) {
      connection.setUser2Response(status);
    }
    // Evaluate connection status if both accepted or declined
    if (connection.getUser1Response() == ConnectionStatus.ACCEPTED
        && connection.getUser2Response() == ConnectionStatus.ACCEPTED) {
      connection.setStatus(ConnectionStatus.ACCEPTED);
    } else if (connection.getUser1Response() == ConnectionStatus.DECLINED
        || connection.getUser2Response() == ConnectionStatus.DECLINED) {
      connection.setStatus(ConnectionStatus.DECLINED);
    }
    return connectionRepository.save(connection);
  }
}
