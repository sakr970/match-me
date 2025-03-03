package dev.kood.match_me.controller;

import java.security.Principal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import dev.kood.match_me.service.ConnectionService;

@RestController
@RequestMapping("/connections")
public class ConnectionController {

    @Autowired
    private ConnectionService connectionService;

    @PostMapping("/accept/{userId}")
    public ResponseEntity<?> acceptConnection(@PathVariable Long userId, Principal principal) {
        Long currentUserId = Long.parseLong(principal.getName());
        connectionService.acceptConnection(currentUserId, userId);
        return ResponseEntity.ok("Connection request accepted");
    }

    @PostMapping("/decline/{userId}")
    public ResponseEntity<?> declineConnection(@PathVariable Long userId, Principal principal) {
        Long currentUserId = Long.parseLong(principal.getName());
        connectionService.declineConnection(currentUserId, userId);
        return ResponseEntity.ok("Connection request declined");
    }

}
