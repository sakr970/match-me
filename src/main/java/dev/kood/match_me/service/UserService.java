package dev.kood.match_me.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import dev.kood.match_me.entities.User;
import dev.kood.match_me.repository.UserRepository;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BCryptPasswordEncoder bCryptPasswordEncoder;

    public boolean checkPassword(String password, String email) {
        // Find the user by username
        User user = userRepository.findByEmail(email);
        
        if (user != null) {
            // Compare the entered password with the stored password hash using BCrypt
            return bCryptPasswordEncoder.matches(password, user.getPassword());
        }
        
        return false;
    }
    public List<User> getAllUsers() {
        return userRepository.findAll();  // Fetch all users from the database
    }
}
