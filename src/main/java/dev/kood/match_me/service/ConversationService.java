package dev.kood.match_me.service;
import dev.kood.match_me.DTO.UserDTO;
import dev.kood.match_me.entities.Conversation;
import dev.kood.match_me.entities.User;
import dev.kood.match_me.repository.ConversationRepository;

import java.util.List;
import java.util.Optional;

import dev.kood.match_me.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ConversationService {
    
    private final ConversationRepository conversationRepository;
    private final UserRepository userRepository;

    @Autowired
    public ConversationService(ConversationRepository conversationRepository, UserRepository userRepository) {
        this.conversationRepository = conversationRepository;
        this.userRepository = userRepository;
    }

    //method to check if a conversation between two users already exists
    public boolean conversationExists(User userA, User userB) {
        return conversationRepository.existsByUser1AndUser2(userA, userB) || conversationRepository.existsByUser1AndUser2(userB, userA);
    }

    public Conversation getConversation(Long conversationID) {
        return conversationRepository.findById(conversationID).get();
    }

    public Conversation createConversation(User userA, User userB) {
        if(conversationExists(userA, userB)) {
            throw new IllegalStateException("Conversation already exists between these users.");
        }

        Conversation conversation = new Conversation();
        conversation.setUser1(userA);
        conversation.setUser2(userB);
        return conversationRepository.save(conversation);
    }

    public List<Conversation> getUserConversations(UserDTO userDTO) {
        User user = userRepository.findById(userDTO.getId())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        List<Conversation> initiatedConversations = conversationRepository.findByUser1(user);
        List<Conversation> receivedConversations = conversationRepository.findByUser2(user);

        initiatedConversations.addAll(receivedConversations);
        return initiatedConversations;
    }

    // public void deleteConversation(User user1, User user2) {
    //     if (!conversationRepository.existsByUser1AndUser2(user1, user2) || !conversationRepository.existsByUser1AndUser2(user2, user1)) return;
    //     Conversation conversation;
    // }


    public Optional<Conversation> getConversationBetweenUsers(User user1, User user2) {
        if (user1 == null || user2 == null) {
            return Optional.empty();
        }
        return conversationRepository.findConversationBetweenUsers(user1, user2);
    }
}
