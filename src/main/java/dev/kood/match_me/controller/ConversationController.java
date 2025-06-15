package dev.kood.match_me.controller;

import dev.kood.match_me.DTO.ConversationDTO;
import dev.kood.match_me.DTO.CreateConversation;
import dev.kood.match_me.DTO.MessageDTO;
import dev.kood.match_me.DTO.UserDTO;
import dev.kood.match_me.entities.Conversation;
import dev.kood.match_me.service.ConversationService;
import dev.kood.match_me.entities.User;
import dev.kood.match_me.service.UserService;
import dev.kood.match_me.configuration.JwtUtil;
import dev.kood.match_me.service.MessageService;
import dev.kood.match_me.repository.ConversationRepository;
import dev.kood.match_me.repository.MessageRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/inbox")
public class ConversationController {
    private final ConversationService conversationService;
    private final JwtUtil jwtUtil;
    private final UserService userService;
    private final MessageService messageService;

    @Autowired
    private final ConversationRepository conversationRepository;

    @Autowired
    private final MessageRepository messageRepository;

    @Autowired
    public ConversationController(ConversationService conversationService, JwtUtil jwtUtil, UserService userService,
            MessageService messageService, ConversationRepository conversationRepository,
            MessageRepository messageRepository) {
        this.conversationService = conversationService;
        this.jwtUtil = jwtUtil;
        this.userService = userService;
        this.messageService = messageService;
        this.conversationRepository = conversationRepository;
        this.messageRepository = messageRepository;
    }

    @GetMapping("/conversations")
    public ResponseEntity<List<ConversationDTO>> getUserConversations(@RequestHeader("Authorization") String token) {
        String jwtToken = token.replace("Bearer ", "");

        if (!jwtUtil.validateToken(jwtToken)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(null);
        }

        String email = jwtUtil.extractEmail(jwtToken);
        User currentUser = userService.getUserByEmail(email);

        UserDTO currentUserDTO = new UserDTO(currentUser.getId(), currentUser.getUsername(), currentUser.getLikes(),
                currentUser.getProfilePicture(), currentUser.getAbout(), currentUser.getCity(),
                currentUser.getRadius());

        List<Conversation> conversations = conversationService.getUserConversations(currentUserDTO);
        List<ConversationDTO> conversationDTOs = conversations.stream()
                .map(ConversationDTO::new)
                .collect(Collectors.toList());
        return ResponseEntity.ok(conversationDTOs);
    }

    @GetMapping("/conversations/{conversationId}")
    public ResponseEntity<ConversationDTO> getConversation(@PathVariable Long conversationId) {
        Conversation conversation = conversationService.getConversation(conversationId);

        ConversationDTO conversationDTO = new ConversationDTO(conversation);
        return ResponseEntity.ok(conversationDTO);

    }

    @PostMapping("/createconvo")
    public ResponseEntity<ConversationDTO> createConversation(@RequestBody CreateConversation request) {
        try {
            User user1 = userService.getUserById(request.getUser1Id());
            User user2 = userService.getUserById(request.getUser2Id());

            if (user1 == null || user2 == null) {
                return ResponseEntity.badRequest().body(null);
            }

            Conversation conversation = conversationService.createConversation(user1, user2);
            return ResponseEntity.ok(new ConversationDTO(conversation));
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(null);
        }
    }

    @GetMapping("/conversation/{conversationId}/messages")
    public ResponseEntity<List<MessageDTO>> getConversationMessages(
            @PathVariable Long conversationId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestHeader("Authorization") String token) {

        String jwtToken = token.replace("Bearer ", "");
        if (!jwtUtil.validateToken(jwtToken)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(null);
        }

        List<MessageDTO> messages = messageService.getMessages(conversationId, page, size);
        return ResponseEntity.ok(messages);
    }

    @GetMapping("/conversation/{conversationId}/messages/count")
    public ResponseEntity<Integer> getMessageCount(@PathVariable Long conversationId) {
        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new IllegalArgumentException("Conversation not found"));
        int count = messageRepository.countByConversation(conversation);
        return ResponseEntity.ok(count);
    }

}
