package dev.kood.match_me.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import dev.kood.match_me.service.UserStatusService;
import dev.kood.match_me.entities.OnlineStatus;

@RestController
@RequestMapping("/user-status")
@CrossOrigin(origins = "http://localhost:3000", allowCredentials = "true")
public class UserStatusController {
    
    private final UserStatusService userStatusService;

    @Autowired
    public UserStatusController(UserStatusService userStatusService) {
        this.userStatusService = userStatusService;
    }

    @GetMapping("/{userId}")
    public ResponseEntity<OnlineStatus> getUserStatus(@PathVariable Long userId) {
        OnlineStatus status = userStatusService.getUserStatus(userId);
        return ResponseEntity.ok(status);
    }
}
