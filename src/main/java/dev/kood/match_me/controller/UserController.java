package dev.kood.match_me.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import dev.kood.match_me.DTO.UserDTO;
import dev.kood.match_me.configuration.JwtUtil;
import dev.kood.match_me.entities.User;
import dev.kood.match_me.service.UserService;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    @Autowired
    private JwtUtil jwtUtil;
    @Autowired
    public UserController(UserService userService) {
        this.userService = userService;
    }

    // User Registration
    @PostMapping("/create")
    public ResponseEntity<?> createUser(@RequestBody User user) {
        String result = userService.registerUser(user);
        if (result.contains("already exists")) {
            return ResponseEntity.badRequest().body(result);
        }

        String token = jwtUtil.generateToken(user.getEmail());

        return ResponseEntity.ok(Map.of(
            "token", token,
            "message", "Registration successful"
        ));
    }

    // User Login
    @PostMapping("/login")
    public ResponseEntity<?> loginUser(@RequestBody Map<String, String> credentials) {
        String email = credentials.get("email");
        String password = credentials.get("password");

        String result = userService.loginUser(email, password);

        if (result.equals("Login successful")) {
            // Generate JWT token
            String token = jwtUtil.generateToken(email);

            // Return the token and a success message
            return ResponseEntity.ok(Map.of(
                "token", token,
                "message", "Login successful"
            ));
        } else {
            return ResponseEntity.status(401).body(Map.of(
                "message", result
            ));
        }
    }

    @PostMapping("/update")
    public ResponseEntity<?> updateUser(@RequestHeader("Authorization") String token, @RequestBody UserDTO updateRequest) {
        try {
            String jwtToken = token.replace("Bearer ", "");

            if (!jwtUtil.validateToken(jwtToken)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid or expired token");
            }

            String email = jwtUtil.extractEmail(jwtToken);
            User user = userService.getUserByEmail(email);

            if (user == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found");
            }

            user.setLikes(updateRequest.getLikes());
            
            userService.updateUser(user);

            return ResponseEntity.ok("User updated successfully");

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error updating user: " + e.getMessage());
        }
    }


    @GetMapping("/me")
    public ResponseEntity<UserDTO> getUser(@RequestHeader("Authorization") String token) {
        String jwtToken = token.replace("Bearer ", "");
        
        if (!jwtUtil.validateToken(jwtToken)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(null);
        }
        
        String email = jwtUtil.extractEmail(jwtToken);
        
        User user = userService.getUserByEmail(email);
        
        UserDTO userDTO = new UserDTO(user.getUsername(), user.getEmail(), user.getLikes());
        
        return ResponseEntity.ok(userDTO);
    }

    @GetMapping("/all")
    public List<User> getAllUsers() {
        return userService.getAllUsers();
    }
    
    @DeleteMapping("/delete")
    public ResponseEntity<String> deleteUser(@RequestHeader("Authorization") String token) {
        String jwtToken = token.replace("Bearer ", "");
        if (!jwtUtil.validateToken(jwtToken)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(null);
        }
        
        String email = jwtUtil.extractEmail(jwtToken);
        
        User user = userService.getUserByEmail(email);
        
        boolean deleted = userService.deleteUser(user.getId());
        
        if (deleted) {
            return ResponseEntity.ok("User deleted successfully");
        } else {
            return ResponseEntity.status(404).body("User not found");
        }
    }
}
