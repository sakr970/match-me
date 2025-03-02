package dev.kood.match_me.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import dev.kood.match_me.entities.*;
import dev.kood.match_me.repository.*;

@Service
public class ConnectionService {
    @Autowired
    private ConnectionRepository connectionRepository;

    @Autowired
    private UserRepository userRepository;

    public void acceptConnection(Long userId1, Long userId2) {
        User user1 = userRepository.findById(userId1)
                .orElseThrow(() -> new IllegalArgumentException("User 1 not found"));
        User user2 = userRepository.findById(userId2)
                .orElseThrow(() -> new IllegalArgumentException("User 2 not found"));

        Connection connection = new Connection();
        connection.setUser1(user1);
        connection.setUser2(user2);
        connection.setStatus("accepted");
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
