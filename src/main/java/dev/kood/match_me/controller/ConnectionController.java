package dev.kood.match_me.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import dev.kood.match_me.DTO.ConnectionDTO;
import dev.kood.match_me.service.ConnectionService;

@RestController
@RequestMapping("/connections")
public class ConnectionController {

    @Autowired
    private ConnectionService recommendationService;

    @GetMapping
    public ResponseEntity<List<ConnectionDTO>> getRecommendations(Principal principal) {
        Long currentUserId = Long.parseLong(principal.getName());
        List<ConnectionDTO> recommendations = recommendationService.getRecommendations(currentUserId);
        return ResponseEntity.ok(recommendations);
    }

    @PostMapping("/accept/{userId}")
    public ResponseEntity<?> acceptRecommendation(@PathVariable Long userId, Principal principal) {
        Long currentUserId = Long.parseLong(principal.getName());
        recommendationService.acceptRecommendations(currentUserId, userId);
        return ResponseEntity.ok("Recommendation accepted (pending mutual acceptance).");
    }

    @PostMapping("/decline/{userId}")
    public ResponseEntity<?> declineRecommendation(@PathVariable Long userId, Principal principal) {
        Long currentUserId = Long.parseLong(principal.getName());
        recommendationService.declineRecommendations(currentUserId, userId);
        return ResponseEntity.ok("Recommendation declined.");
    }
}