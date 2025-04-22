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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import java.util.List;
import java.util.stream.Collectors;
import java.util.Optional;

@RestController
@RequestMapping("/inbox")
public class ConversationController {
    private final ConversationService conversationService;
    private final JwtUtil jwtUtil;
    private final UserService userService;
    private final MessageService messageService;

    @Autowired
    public ConversationController(ConversationService conversationService, JwtUtil jwtUtil, UserService userService, MessageService messageService) {
        this.conversationService = conversationService;
        this.jwtUtil = jwtUtil;
        this.userService = userService;
        this.messageService = messageService;
    }

    @GetMapping("/conversations")
    public ResponseEntity<List<ConversationDTO>> getUserConversations(@RequestHeader("Authorization") String token) {
        String jwtToken = token.replace("Bearer ", "");

        if (!jwtUtil.validateToken(jwtToken)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(null);
        }

        String email = jwtUtil.extractEmail(jwtToken);
        User currentUser = userService.getUserByEmail(email);

        UserDTO currentUserDTO = new UserDTO(currentUser.getId(), currentUser.getUsername(), currentUser.getLikes(), currentUser.getProfilePicture(), currentUser.getBio(), currentUser.getCity(), currentUser.getRadius());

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
    public ResponseEntity<List<MessageDTO>> getConversationMessages(@PathVariable Long conversationId, @RequestHeader("Authorization") String token) {
        String jwtToken = token.replace("Bearer ", "");

        if (!jwtUtil.validateToken(jwtToken)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(null);
        }

        List<MessageDTO> messages = messageService.getMessages(conversationId);
        return ResponseEntity.ok(messages);
    }

    @GetMapping("/conversation/{user1Id}/{user2Id}")
    public ResponseEntity<?> getConversationByUsers(@PathVariable Long user1Id, @PathVariable Long user2Id) {
        try {
            User user1 = userService.getUserById(user1Id);
            User user2 = userService.getUserById(user2Id);

            if (user1 == null || user2 == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("One or both users not found");
            }

            Optional<Conversation> conversationOpt = conversationService.getConversationBetweenUsers(user1, user2);

            if(conversationOpt.isPresent()) {
                Conversation conversation = conversationOpt.get();
                return ResponseEntity.ok(new ConversationDTO(conversation));
            } else {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("No conversation found between these users");
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error: " + e.getMessage());
        }
    }
}
