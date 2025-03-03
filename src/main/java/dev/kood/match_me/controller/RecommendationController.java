package dev.kood.match_me.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import dev.kood.match_me.DTO.RecommendationDTO;
import dev.kood.match_me.service.RecommendationService;

@RestController
@RequestMapping("/recommendations")
public class RecommendationController {

    @Autowired
    private RecommendationService recommendationService;

    @GetMapping
    public ResponseEntity<List<RecommendationDTO>> getRecommendations(Principal principal) {
        // Assume principal.getName() returns the current user's id as a string
        Long currentUserId = Long.parseLong(principal.getName());
        List<RecommendationDTO> recommendations = recommendationService.getRecommendations(currentUserId);
        return ResponseEntity.ok(recommendations);
    }
}
