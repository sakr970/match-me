package dev.kood.match_me.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import dev.kood.match_me.entities.*;
import dev.kood.match_me.entities.Connection.ConnectionStatus;
import dev.kood.match_me.entities.Connection.ResponseStatus;
import dev.kood.match_me.repository.*;
import jakarta.transaction.Transactional;

@Service
public class ConnectionService {
  @Autowired
  private ConnectionRepository connectionRepository;

  // Update user response on recommendation
  @Transactional
  public Connection RespondToConnection(User currentUser, Long connectionId, boolean accepted) {
    Optional<Connection> optionalConnection = connectionRepository.findById(connectionId);
    if (!optionalConnection.isPresent()) {
      return null;
    }

    Connection connection = optionalConnection.get();

    if (connection.getUser1().getUserId().equals(currentUser.getUserId())) {
      connection.setUser1Response(accepted ? ResponseStatus.ACCEPTED : ResponseStatus.DECLINED);
    } else if (connection.getUser2().getUserId().equals(currentUser.getUserId())) {
      connection.setUser2Response(accepted ? ResponseStatus.ACCEPTED : ResponseStatus.DECLINED);
    }

    // Evaluate connection status
    if (connection.getUser1Response() == ResponseStatus.ACCEPTED &&
        connection.getUser2Response() == ResponseStatus.ACCEPTED) {
      connection.setStatus(ConnectionStatus.CONNECTED);
    } else if (connection.getUser1Response() == ResponseStatus.DECLINED ||
        connection.getUser2Response() == ResponseStatus.DECLINED) {
      connection.setStatus(ConnectionStatus.REJECTED);
    }
    return connectionRepository.save(connection);
  }

  // Retrive paginated connections for users
  public List<Connection> getUserConnections(User user) {
    List<Connection> connections = connectionRepository.findByStatusAndUser(ConnectionStatus.CONNECTED, user);
    return connections;
  }

}
