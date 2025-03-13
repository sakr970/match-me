package dev.kood.match_me.controller;

import java.security.Principal;
import java.util.*;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import dev.kood.match_me.entities.*;
import dev.kood.match_me.repository.ConnectionRepository;

@RestController
@RequestMapping("/friends")
public class FriendsController {

    @Autowired
    private ConnectionRepository connectionRepository;

    @GetMapping
    public ResponseEntity<List<User>> getFriends(Principal principal) {
        Long currentUserId = Long.parseLong(principal.getName());
        List<Connection> connections = connectionRepository.findAcceptedConnections(currentUserId);
        List<User> friends = new ArrayList<>();
        for (Connection conn : connections) {
            if (conn.getUser1().getUserId().equals(currentUserId)) {
                friends.add(conn.getUser2());
            } else {
                friends.add(conn.getUser1());
            }
        }
        return ResponseEntity.ok(friends);
    }
}
