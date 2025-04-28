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
import dev.kood.match_me.repository.MessageRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;
import java.util.Optional;
import java.util.ArrayList;

@Controller
public class MessageController {
    
    private final MessageService messageService;
    private final SimpMessagingTemplate messagingTemplate;
    private final UserRepository userRepository;
    private final ConversationRepository conversationRepository;
    private final JwtUtil jwtUtil;
    private final ConversationService conversationService;
    private final MessageRepository messageRepository;


    @Autowired
    public MessageController(MessageService messageService, SimpMessagingTemplate messagingTemplate, UserRepository userRepository, ConversationRepository conversationRepository, JwtUtil jwtUtil, ConversationService conversationService, MessageRepository messageRepository) {
        this.messageService = messageService;
        this.messagingTemplate = messagingTemplate;
        this.userRepository = userRepository;
        this.conversationRepository = conversationRepository;
        this.jwtUtil= jwtUtil;
        this.conversationService = conversationService;
        this.messageRepository = messageRepository;
    }

    @MessageMapping("/conversation/{conversationId}/messages")
    @SendTo("topic/conversation/{conversationId}/messages")
    public List<MessageDTO> getMessages(@DestinationVariable Long conversationId) {
        return messageService.getMessages(conversationId);
    }

    @MessageMapping("/conversation/{conversationId}/send")
    public void sendMessage(@DestinationVariable Long conversationId, MessageDTO messageDTO) {
        MessageDTO newMessage = messageService.sendMessage(
            conversationId,
            messageDTO.getSenderId(),
            messageDTO.getContent()
        );

        messagingTemplate.convertAndSend("/topic/conversation/" + conversationId, newMessage);

        //getting conversation to find out who the recipient is
        Optional<Conversation> conversationOptional = conversationRepository.findById(conversationId);
        if (conversationOptional.isPresent()) {
            Conversation conversation = conversationOptional.get();
            Long recipientId;

            //determine the recipient(not sender)
            if(conversation.getUser1().getId().equals(messageDTO.getSenderId())) {
                recipientId = conversation.getUser2().getId();
            } else {
                recipientId = conversation.getUser1().getId();
            }

            //getting unread count for the conversation
            Optional<User> recipientOptional = userRepository.findById(recipientId);
            if(recipientOptional.isPresent()) {
                User recipient = recipientOptional.get();
                int unreadCount = messageService.getUnreadMessageCount(conversation, recipient);

                //send notification about unread messagesto recipient subscibed topic
                UnreadMessageCountDTO unreadDTO = new UnreadMessageCountDTO(conversationId, unreadCount);
                messagingTemplate.convertAndSendToUser(
                    recipientId.toString(),
                    "/queue/unread",
                    unreadDTO
                );

                //also send to global unread notifications topic
                messagingTemplate.convertAndSend(
                    "/topic/user/" + recipientId + "/unread",
                    unreadDTO
                );
            }
        }
    }

    @MessageMapping("/conversation/{conversationId}/typing")
    public void typingIndicator(@DestinationVariable Long conversationId, TypingDTO typingDTO) {
        //forwarding typing status to subscribers of this topic
        messagingTemplate.convertAndSend("/topic/conversation/" + conversationId + "/typing", typingDTO);
    }

    //REST endpoint to get total unread message count
    @GetMapping("/api/messages/unread/count")
    @ResponseBody
    public int getTotalUnreadCount(@RequestHeader("Authorization") String token) {
        //extracting userId from token using JWTUtil
        Long userId = jwtUtil.extractUserId(token.replace("Bearer ", ""));
        User user = userRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("User not found"));

        return messageService.getTotalUnreadMessageCount(user);
    }

    //REST endpoint to get total unread message counts by conversation
    @GetMapping("/api/messages/unread/conversations")
    @ResponseBody
    public List<UnreadMessageCountDTO> getUnreadCountsByConversation(@RequestHeader("Authorization") String token) {
        //extracting userId from token using JWTUtil
        Long userId = jwtUtil.extractUserId(token.replace("Bearer ", ""));
        User user = userRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("User not found"));
        UserDTO userDTO= new UserDTO(userId);
        
        List<Conversation> userConversations = conversationService.getUserConversations(userDTO);
        List<UnreadMessageCountDTO> unreadMessageCountDTOs = new ArrayList<>();

        for (Conversation conversation : userConversations) {
            UnreadMessageCountDTO unreadMessageCountDTO = new UnreadMessageCountDTO(
                conversation.getId(),
                messageService.getUnreadMessageCount(conversation, user)
            );
            unreadMessageCountDTOs.add(unreadMessageCountDTO);
        }

        return unreadMessageCountDTOs;
    }

    //websocket endpoint to mark messages as read
    @MessageMapping("/conversation/{conversationId}/markAsRead")
    public void markMessagesAsRead(@DestinationVariable Long conversationId, Long userId) {
        Optional<Conversation> conversationOptional = conversationRepository.findById(conversationId);
        Optional<User> userOptional = userRepository.findById(userId);

        if(conversationOptional.isPresent() && userOptional.isPresent()) {
            messageService.markMessagesAsRead(conversationOptional.get(), userOptional.get());

            //notifying user that messages have been marked as read
            UnreadMessageCountDTO unreadDTO = new UnreadMessageCountDTO(conversationId, 0);
            messagingTemplate.convertAndSendToUser(
                userId.toString(),
                "/queue/unread",
                unreadDTO
            );

            //also sending to global unread topic
            messagingTemplate.convertAndSend(
                "/topic/user/" + userId + "/unread",
                unreadDTO
            );
        }
    }

    @GetMapping("/conversation/{conversationId}/message/count")
    public ResponseEntity<Integer> getMessageCount(@PathVariable Long conversationId) {
        Conversation conversation = conversationRepository.findById(conversationId).orElseThrow(() -> new IllegalArgumentException("Conversation not found"));
        int count = messageRepository.countByConversation(conversation);
        return ResponseEntity.ok(count);
    }



}
