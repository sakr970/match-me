package dev.kood.match_me.controller;

import dev.kood.match_me.service.MessageService;
import dev.kood.match_me.DTO.MessageDTO;
import dev.kood.match_me.DTO.TypingDTO;
import dev.kood.match_me.DTO.UnreadMessageCountDTO;
import dev.kood.match_me.DTO.UserDTO;
import dev.kood.match_me.entities.Conversation;
import dev.kood.match_me.entities.User;
import dev.kood.match_me.repository.ConversationRepository;
import dev.kood.match_me.repository.UserRepository;
import dev.kood.match_me.configuration.JwtUtil;
import dev.kood.match_me.service.ConversationService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.ArrayList;

@Controller
@RequestMapping("/api/messages")
public class MessageController {

    private final MessageService messageService;
    private final UserRepository userRepository;
    private final ConversationRepository conversationRepository;
    private final JwtUtil jwtUtil;
    private final ConversationService conversationService;

    @Autowired
    public MessageController(MessageService messageService, UserRepository userRepository,
            ConversationRepository conversationRepository, JwtUtil jwtUtil,
            ConversationService conversationService) {
        this.messageService = messageService;
        this.userRepository = userRepository;
        this.conversationRepository = conversationRepository;
        this.jwtUtil = jwtUtil;
        this.conversationService = conversationService;
    }

    // Get all messages in a conversation (paginated)
    @GetMapping("/conversation/{conversationId}/messages")
    public List<MessageDTO> getMessages(
            @DestinationVariable Long conversationId,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "30") int size) {
        return messageService.getMessages(conversationId, page, size);
    }

    // Send a message in a conversation
    @PostMapping("/conversation/{conversationId}/send")
    public MessageDTO sendMessage(@DestinationVariable Long conversationId, MessageDTO messageDTO) {
        return messageService.sendMessage(
                conversationId,
                messageDTO.getSenderId(),
                messageDTO.getContent());
    }

    // REST endpoint to get total unread message count
    @GetMapping("/unread/count")
    @ResponseBody
    public int getTotalUnreadCount(@RequestHeader("Authorization") String token) {
        // extracting userId from token using JWTUtil
        Long userId = jwtUtil.extractUserId(token.replace("Bearer ", ""));
        User user = userRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("User not found"));

        return messageService.getTotalUnreadMessageCount(user);
    }

    // REST endpoint to get total unread message counts by conversation
    @GetMapping("/unread/conversations")
    public List<UnreadMessageCountDTO> getUnreadCountsByConversation(@RequestHeader("Authorization") String token) {
        // extracting userId from token using JWTUtil
        Long userId = jwtUtil.extractUserId(token.replace("Bearer ", ""));
        User user = userRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("User not found"));
        UserDTO userDTO = new UserDTO(userId);

        List<Conversation> userConversations = conversationService.getUserConversations(userDTO);
        List<UnreadMessageCountDTO> unreadMessageCountDTOs = new ArrayList<>();

        for (Conversation conversation : userConversations) {
            UnreadMessageCountDTO unreadMessageCountDTO = new UnreadMessageCountDTO(
                    conversation.getId(),
                    messageService.getUnreadMessageCount(conversation, user));
            unreadMessageCountDTOs.add(unreadMessageCountDTO);
        }
        return unreadMessageCountDTOs;
    }

    // Mark all message as read
    @PostMapping("/conversation/{conversationId}/markAsRead")
    public void markMessagesAsRead(@DestinationVariable Long conversationId, Long userId) {
        Optional<Conversation> conversationOptional = conversationRepository.findById(conversationId);
        Optional<User> userOptional = userRepository.findById(userId);

        if (conversationOptional.isPresent() && userOptional.isPresent()) {
            messageService.markMessagesAsRead(conversationOptional.get(), userOptional.get());
        }
    }

    @PostMapping("/conversation/{conversationId}/typing")
    public void typingIndicator(@DestinationVariable Long conversationId, TypingDTO typingDTO) {
        // forwarding typing status to subscribers of this topic
    }

}
