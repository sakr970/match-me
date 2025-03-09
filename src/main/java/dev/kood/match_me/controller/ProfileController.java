package dev.kood.match_me.controller;

import java.security.Principal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import dev.kood.match_me.entities.Profile;
import dev.kood.match_me.exception.ResourceNotFoundException;
import dev.kood.match_me.repository.ProfileRepository;
import dev.kood.match_me.repository.UserRepository;

@RestController
@RequestMapping("/profile")
public class ProfileController {
    @Autowired
    private ProfileRepository profileRepository;

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/me")
    public ResponseEntity<Profile> getMyProfile(Principal Principal) {
        Long currentUserId = Long.parseLong(Principal.getName());
        Profile profile = profileRepository.findByUser_UserId(currentUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Profile not found"));
        return ResponseEntity.ok(profile);
    }
}
