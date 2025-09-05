package dev.kood.match_me.service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import dev.kood.match_me.entities.User;
import dev.kood.match_me.exception.ResourceNotFoundException;
import dev.kood.match_me.repository.UserRepository;
import dev.kood.match_me.entities.Connection;
import dev.kood.match_me.entities.Conversation;
import dev.kood.match_me.repository.ConnectionRepository;
import dev.kood.match_me.repository.ConversationRepository;
import dev.kood.match_me.repository.MessageRepository;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final ConnectionService connectionService;
    private final ConnectionRepository connectionRepository;
    private final ConversationRepository conversationRepository;
    private final MessageRepository messageRepository;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder,
            ConnectionService connectionService, ConnectionRepository connectionRepository,
            ConversationRepository conversationRepository, MessageRepository messageRepository) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.connectionService = connectionService;
        this.connectionRepository = connectionRepository;
        this.conversationRepository = conversationRepository;
        this.messageRepository = messageRepository;
    }

    // Register a new user
    public String registerUser(User user) {
        // Check if email or username already exists
        if (userRepository.findByEmail(user.getEmail()).isPresent()) {
            throw new IllegalArgumentException("Email already exists");
        }
        if (userRepository.findByUsername(user.getUsername()).isPresent()) {
            throw new IllegalArgumentException("Username already exists");
        }

        // Hash the user's password before saving
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        userRepository.save(user);

        return "User registered successfully";
    }

    // Login a user
    public String loginUser(String email, String password) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        if (user != null && passwordEncoder.matches(password, user.getPassword())) {
            return "Login successful";
        }
        return "Invalid email or password";
    }

    public boolean checkPassword(String password, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return user != null && passwordEncoder.matches(password, user.getPassword());
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @Transactional
    public boolean deleteUser(Long id) {
        Optional<User> userOpt = userRepository.findById(id);
        if (userOpt.isPresent()) {
            User user = userOpt.get();

            // deleting connections with this user
            List<Connection> connections = connectionRepository.findAllByUser(user);
            connectionRepository.deleteAll(connections);

            // finding all conversations with this user
            List<Conversation> user1Conversations = conversationRepository.findByUser1(user);
            List<Conversation> user2Conversations = conversationRepository.findByUser2(user);

            user1Conversations.addAll(user2Conversations); // combining both lists
            for (Conversation conversation : user1Conversations) {
                messageRepository.deleteAll(conversation.getMessages()); // deleting all messages in the conversation
                conversationRepository.delete(conversation); // deleting the conversation
            }

            userRepository.delete(user); // deleting the user
            return true;
        }
        return false;
    }

    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    public User saveUser(User user) {
        return userRepository.save(user);
    }

    public String updateUser(User user) {
        userRepository.save(user);
        connectionService.generateRecommendations(user);
        return "Update successful!";
    }

    public String saveImage(MultipartFile file) throws IOException {
        String staticDir = "src/main/resources/static/profile_pictures/";

        File uploadDir = new File(staticDir);
        if (!uploadDir.exists()) {
            uploadDir.mkdirs();
        }

        String fileName = UUID.randomUUID().toString() + "_" + file.getOriginalFilename();
        String filePath = staticDir + fileName;

        Files.write(Paths.get(filePath), file.getBytes());

        return fileName;
    }

    public void deleteImage(String imagePath) {
        String staticDir = "src/main/resources/static/profile_pictures/";
        try {
            File file = new File(staticDir + imagePath);
            if (file.exists()) {
                file.delete();
            }
        } catch (Exception e) {
            System.err.println("Failed to delete image: " + e.getMessage());
        }
    }

    public Double getRadius(User user) {
        return user.getRadius() != null ? user.getRadius() : 4000.0; // Default radius
    }

    public List<User> getUsersByIds(List<Long> ids) {
        return userRepository.findAllById(ids);
    }
}