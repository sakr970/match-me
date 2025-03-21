package dev.kood.match_me.service;
import dev.kood.match_me.entities.Conversation;
import dev.kood.match_me.entities.User;
import dev.kood.match_me.repository.ConversationRepository;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ConversationService {
    
    private final ConversationRepository conversationRepository;

    @Autowired
    public ConversationService(ConversationRepository conversationRepository) {
        this.conversationRepository = conversationRepository;
    }

    //method to check if a conversation between two users already exists
    public boolean conversationExists(User userA, User userB) {
        return conversationRepository.existsByUser1AndUser2(userA, userB) || conversationRepository.existsByUser1AndUser2(userB, userA);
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

    public List<Conversation> getUserConversations(User user) {
        List<Conversation> initiatedConversations = conversationRepository.findByUser1(user);
        List<Conversation> receivedConversations = conversationRepository.findByUser2(user);

        initiatedConversations.addAll(receivedConversations);
        return initiatedConversations;
    }


}
