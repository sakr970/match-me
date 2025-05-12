package dev.kood.match_me.controller;
import dev.kood.match_me.DTO.*;
import dev.kood.match_me.configuration.JwtUtil;
import dev.kood.match_me.entities.User;
import dev.kood.match_me.exception.ResourceNotFoundException;
import dev.kood.match_me.service.ConnectionService;
import dev.kood.match_me.service.UserService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    @Autowired
    private ConnectionService connectionService;

    @Autowired
    private JwtUtil jwtUtil;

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

        String token = jwtUtil.generateToken(user.getEmail(), user.getId());

        return ResponseEntity.ok(Map.of(
                "token", token,
                "message", "Registration successful"));
    }

    // User Login
    @PostMapping("/signin")
    public ResponseEntity<?> loginUser(@RequestBody Map<String, String> credentials) {
        String email = credentials.get("email");
        String password = credentials.get("password");

        String result = userService.loginUser(email, password);

        if (result.equals("Login successful")) {

            // getting the user and then the userId
            User user = userService.getUserByEmail(email);
            Long userId = user.getId();

            // Generate JWT token
            String token = jwtUtil.generateToken(email, userId);
            // Return the token and a success message
            return ResponseEntity.ok(Map.of(
                    "token", token,
                    "message", "Login successful"));
        } else {
            return ResponseEntity.status(401).body(Map.of(
                    "message", result));
        }
    }

    @PutMapping("/update")
    public ResponseEntity<?> updateUser(
            @RequestHeader("Authorization") String token,
            @RequestParam(value = "file", required = false) MultipartFile file,
            @RequestParam(value = "likes", required = false) List<String> likes,
            @RequestParam(value = "bio", required = false) String bio,
            @RequestParam(value = "location", required = false) String location,
            @RequestParam(value = "latitude", required = false) String latitude,
            @RequestParam(value = "longitude", required = false) String longitude,
            @RequestParam(value = "radius", required = false) String radius,
            @RequestParam(value = "targetLike", required = false) String targetLike,
            @RequestParam(value = "deleteProfilePicture", required = false) Boolean deleteProfilePicture) {

        try {
            String jwtToken = token.replace("Bearer ", "");
            System.out.println("File received: " + (file != null ? file.getOriginalFilename() : "No file uploaded"));

            if (!jwtUtil.validateToken(jwtToken)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid or expired token");
            }

            String email = jwtUtil.extractEmail(jwtToken);
            User user = userService.getUserByEmail(email);

            if (user == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found");
            }

            String oldProfilePicture = user.getProfilePicture();
            // Save new profile picture if provided
            if (Boolean.TRUE.equals(deleteProfilePicture)) {
                if (oldProfilePicture != null) {
                    userService.deleteImage(oldProfilePicture);
                    user.setProfilePicture(null);
                }
            } else if(file != null && !file.isEmpty()) {
                if (oldProfilePicture != null) {
                    userService.deleteImage(oldProfilePicture);
                }
                String imagePath = userService.saveImage(file);
                user.setProfilePicture(imagePath);
            }

            // Update username if provided
            if (likes != null && !likes.isEmpty()) {
                user.setLikes(likes);
            }
            if (bio != null && !bio.isEmpty()) {
                user.setBio(bio);
            }
            if (location != null && !location.isEmpty()) {
                user.setCity(location);
            }
            if (latitude != null && !latitude.isEmpty()) {
                double latitudeDouble = Double.valueOf(latitude);
                System.out.println("Latitude: " + latitudeDouble);
                user.setLatitude(latitudeDouble);
            }
            if (longitude != null && !longitude.isEmpty()) {
                double longitudeDouble = Double.valueOf(longitude);
                user.setLongitude(longitudeDouble);
            }
            if (radius != null && !radius.isEmpty()) {
                double radiusDouble = Double.valueOf(radius);
                user.setRadius(radiusDouble);
            }

            if (targetLike != null) {
                user.setTargetLike(targetLike);
            }

            userService.updateUser(user);

            return ResponseEntity.ok("User updated successfully");

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error updating user: " + e.getMessage());
        }
    }

    @GetMapping("/me")
    public ResponseEntity<UsersDTO> getUserDetails(@RequestHeader("Authorization") String token) {
        Long id = jwtUtil.extractUserId(token.replace("Bearer ", ""));
        String jwtToken = token.replace("Bearer ", "");

        if (!jwtUtil.validateToken(jwtToken)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(null);
        }

        User user = new User();
        try {
            user = userService.getUserById(id);
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build(); // when other is not in db
        }

        UsersDTO usersDTO = new UsersDTO(user.getId(), user.getEmail(), user.getUsername(), user.getProfilePicture(), user.getTargetLike());

        // Add profile URL
        usersDTO.setProfileUrl("/users/" + id + "/profile");
        
        // Add profile picture URL
        if (user.getProfilePicture() != null) {
            usersDTO.setProfilePictureUrl("http://localhost:8080/profile_pictures/" + user.getProfilePicture());
        } else {
            usersDTO.setProfilePictureUrl("http://localhost:8080/default.png");
        }

        return ResponseEntity.ok(usersDTO);
    }

    @GetMapping("/me/profile")
    public ResponseEntity<UsersProfileDTO> getUserProfileDetails(@RequestHeader("Authorization") String token) {
        Long id = jwtUtil.extractUserId(token.replace("Bearer ", ""));
        String jwtToken = token.replace("Bearer ", "");

        if (!jwtUtil.validateToken(jwtToken)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(null);
        }

        User user = new User();
        try {
            user = userService.getUserById(id);
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build(); // when other is not in db
        }

        UsersProfileDTO usersProfileDTO = new UsersProfileDTO(user.getId(), user.getBio());

        return ResponseEntity.ok(usersProfileDTO);
    }

    @GetMapping("/me/bio")
    public ResponseEntity<UsersBioDTO> getUserBioDetails(@RequestHeader("Authorization") String token) {
        Long id = jwtUtil.extractUserId(token.replace("Bearer ", ""));
        String jwtToken = token.replace("Bearer ", "");

        if (!jwtUtil.validateToken(jwtToken)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(null);
        }

        User user = new User();
        try {
            user = userService.getUserById(id);
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build(); // when other is not in db
        }

        UsersBioDTO usersBioDTO = new UsersBioDTO(user.getId(), user.getLikes());

        return ResponseEntity.ok(usersBioDTO);
    }

    @GetMapping("/me/location")
    public ResponseEntity<UsersLocationDTO> getUserLocationDetails(@RequestHeader("Authorization") String token) {
        String email = jwtUtil.extractEmail(token.replace("Bearer ", ""));
        String jwtToken = token.replace("Bearer ", "");

        if (!jwtUtil.validateToken(jwtToken)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(null);
        }

        User user = userService.getUserByEmail(email);

        if (user == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        UsersLocationDTO usersLocationDTO = new UsersLocationDTO(user.getId(), user.getCity(), user.getLongitude(),
                user.getLatitude(), user.getRadius());

        return ResponseEntity.ok(usersLocationDTO);
    }

    @GetMapping("/all")
    public List<UserDTO> getAllUsers() {
        return userService.getAllUsers().stream()
                .map(user -> new UserDTO(user.getId(), user.getEmail(), user.getUsername(), user.getLikes(),
                        user.getProfilePicture(), user.getBio(), user.getCity(), user.getRadius(), user.getLatitude(),
                        user.getLongitude()))
                .toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<UsersDTO> getDetails(@RequestHeader("Authorization") String token,
            @PathVariable Long id) {
        String email = jwtUtil.extractEmail(token.replace("Bearer ", ""));
        String jwtToken = token.replace("Bearer ", "");

        if (!jwtUtil.validateToken(jwtToken)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(null); // 401 Unauthorized
        }

        User user = userService.getUserByEmail(email);
        User otheruser;
        try {
            otheruser = userService.getUserById(id);
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build(); // when other is not in db
        }

        if (!connectionService.canViewUser(user, id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build(); // Hidden if exists but no access
        }

        UsersDTO usersDTO = new UsersDTO(otheruser.getId(), otheruser.getUsername(), otheruser.getProfilePicture());

        usersDTO.setProfileUrl("http://localhost:3000/users/" + id + "/profile");

        if (otheruser.getProfilePicture() != null) {
            usersDTO.setProfilePictureUrl("http://localhost:8080/profile_pictures/" + otheruser.getProfilePicture());
        } else {
            usersDTO.setProfilePictureUrl("http://localhost:8080/default.png");
        }

        return ResponseEntity.ok(usersDTO);
    }

    @GetMapping("/{id}/profile")
    public ResponseEntity<UsersProfileDTO> getProfile(@RequestHeader("Authorization") String token,
            @PathVariable Long id) {
        String email = jwtUtil.extractEmail(token.replace("Bearer ", ""));
        String jwtToken = token.replace("Bearer ", "");

        if (!jwtUtil.validateToken(jwtToken)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(null); // 401 Unauthorized
        }

        User user = userService.getUserByEmail(email);
        User otheruser;
        try {
            otheruser = userService.getUserById(id);
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build(); // when other is not in db
        }

        if (!connectionService.canViewUser(user, id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build(); // Hidden if exists but no access
        }

        UsersProfileDTO usersProfileDTO = new UsersProfileDTO(otheruser.getId(), otheruser.getBio());
        return ResponseEntity.ok(usersProfileDTO);
    }

    @GetMapping("/{id}/bio")
    public ResponseEntity<UsersBioDTO> getBioDetails(@RequestHeader("Authorization") String token,
            @PathVariable Long id) {
        String email = jwtUtil.extractEmail(token.replace("Bearer ", ""));
        String jwtToken = token.replace("Bearer ", "");

        if (!jwtUtil.validateToken(jwtToken)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(null); // 401 Unauthorized
        }

        User user = userService.getUserByEmail(email);
        User otheruser;
        try {
            otheruser = userService.getUserById(id);
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build(); // when other is not in db
        }

        if (!connectionService.canViewUser(user, id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build(); // Hidden if exists but no access
        }

        UsersBioDTO usersBioDTO = new UsersBioDTO(otheruser.getId(), otheruser.getLikes());

        return ResponseEntity.ok(usersBioDTO);
    }

    @GetMapping("/{id}/location")
    public ResponseEntity<UsersLocationDTO> getLocationDetails(@RequestHeader("Authorization") String token,
            @PathVariable Long id) {
        String email = jwtUtil.extractEmail(token.replace("Bearer ", ""));
        String jwtToken = token.replace("Bearer ", "");

        if (!jwtUtil.validateToken(jwtToken)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(null); // 401 Unauthorized
        }

        User user = userService.getUserByEmail(email);
        User otheruser;
        try {
            otheruser = userService.getUserById(id);
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build(); // when other is not in db
        }

        if (!connectionService.canViewUser(user, id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build(); // Hidden if exists but no access
        }
        UsersLocationDTO usersLocationDTO = new UsersLocationDTO(otheruser.getId(), otheruser.getCity(), otheruser.getLongitude(),
                otheruser.getLatitude(), otheruser.getRadius());

        return ResponseEntity.ok(usersLocationDTO);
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
