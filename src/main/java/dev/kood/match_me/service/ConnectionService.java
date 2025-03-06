package dev.kood.match_me.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import dev.kood.match_me.entities.*;
import dev.kood.match_me.exception.ResourceNotFoundException;
import dev.kood.match_me.repository.*;

@Service
public class ConnectionService {
  @Autowired
  private ConnectionRepository connectionRepository;

  @Autowired
  private UserRepository userRepository;

  public void acceptConnection(Long userId1, Long userId2) {
    Connection connection = connectionRepository.findByUsers(userId1, userId2)
        .orElseGet(() -> {
          Connection c = new Connection();
          User user1 = userRepository.findById(userId1)
              .orElseThrow(() -> new ResourceNotFoundException("User 1 not found"));
          User user2 = userRepository.findById(userId2)
              .orElseThrow(() -> new ResourceNotFoundException("User 2 not found"));
          c.setUser1(user1);
          c.setUser2(user2);
          return c;
        });

    // If already accepted or declined, do nothing
    if ("DECLINED".equals(connection.getStatus()) || "ACCEPTED".equals(connection.getStatus()))
      return;

    // Update connection status
    if (connection.getUser1().getUserId().equals(userId1)) {
      connection.setUser1Accept(true);
    } else {
      connection.setUser2Accept(true);
    }

    // Update connection status if both users accept
    if (Boolean.TRUE.equals(connection.getUser1Accept())
        && Boolean.TRUE.equals(connection.getUser2Accept())) {
      connection.setStatus("ACCEPTED");
    } else {
      connection.setStatus("PENDING");
    }
    connectionRepository.save(connection);
  }

  public void declineConnection(Long userId1, Long userId2) {
    User user1 = userRepository.findById(userId1)
        .orElseThrow(() -> new IllegalArgumentException("User 1 not found"));
    User user2 = userRepository.findById(userId2)
        .orElseThrow(() -> new IllegalArgumentException("User 2 not found"));
    Connection connection = new Connection();
    connection.setUser1(user1);
    connection.setUser2(user2);
    connection.setStatus("declined");
    connectionRepository.save(connection);
  }
}
