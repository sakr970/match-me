package dev.kood.match_me.controller.graphql;

import java.util.stream.Collectors;

import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.graphql.data.method.annotation.SchemaMapping;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import java.util.List;
import java.util.Optional;

import org.springframework.graphql.data.method.annotation.MutationMapping;
import java.util.ArrayList;

import dev.kood.match_me.DTO.UserDTO;
import dev.kood.match_me.entities.Connection;
import dev.kood.match_me.entities.Conversation;
import dev.kood.match_me.entities.User;
import dev.kood.match_me.exception.ResourceNotFoundException;
import dev.kood.match_me.service.ConnectionService;
import dev.kood.match_me.service.ConversationService;
import dev.kood.match_me.service.UserService;

@Controller
public class GraphQLController {
    private final UserService userService;
    private final ConnectionService connectionService;
    private final ConversationService conversationService;

    public GraphQLController(UserService userService, ConnectionService connectionService, ConversationService conversationService) {
        this.userService = userService;
        this.connectionService = connectionService;
        this.conversationService = conversationService;
    }

    @QueryMapping
    public User user(@Argument Long id) {
        return userService.getUserById(id);
    }

    @QueryMapping
    public User me() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        return userService.getUserByEmail(email);
    }

    @SchemaMapping(typeName =  "User")
    public Bio bio(User user) {
        return new Bio(user.getId(), user.getAboutMe(), user);
    }

    @SchemaMapping(typeName = "User")
    public Profile profile(User user) {
        return new Profile(user.getId(), user.getAboutMe(), user.getCity(), user);
    }

    @SchemaMapping(typeName = "User", field = "profilePictureUrl")
    public String profilePictureUrl(User user) {
        if(user.getProfilePicture() != null) {
            return "http://localhost:8080/profile_pictures/" + user.getProfilePicture();
        } else {
            return "http://localhost:8080/default.png";
        }
    }

    @QueryMapping
    public Bio bio(@Argument Long id) {
        User user = userService.getUserById(id);
        return new Bio(user.getId(), user.getAboutMe(), user);
    }

    @QueryMapping
    public Profile profile(@Argument Long id) {
        User user = userService.getUserById(id);
        return new Profile(user.getId(), user.getAboutMe(), user.getCity(), user);
    }

    @QueryMapping public Bio myBio() {
        User user = me();
        return new Bio(user.getId(), user.getAboutMe(), user);
    }

    @QueryMapping
    public Profile myProfile() {
        User user = me();
        return new Profile(user.getId(), user.getAboutMe(), user.getCity(), user);
    }

    @QueryMapping
    public List<User> recommendations(@Argument Long userId) {
        User user = userService.getUserById(userId);

        return connectionService.getPendingRecommendation(user)
            .stream()
            .map(connection -> {
                return connection.getUser1().getId().equals(user.getId())
                    ? connection.getUser2()
                    : connection.getUser1();
            })
            .collect(Collectors.toList());
    }

    @QueryMapping
    public List<User> connections(@Argument Long userId) {
        User user = userService.getUserById(userId);

        return connectionService.getConnectionsDTO(user)
            .stream()
            .map(dto -> userService.getUserById(dto.getUserId()))
            .collect(Collectors.toList());
        
    }

    @QueryMapping
    public List<User> outstandingRecommendations(@Argument Long userId) {
        User user = userService.getUserById(userId);

        return connectionService.getOutstandingDTO(user)
            .stream()
            .map(dto -> userService.getUserById(dto.getUserId()))
            .collect(Collectors.toList());
    }

   @MutationMapping
   public ConnectionResponse respondToRecommendation(
            @Argument Long userId,
            @Argument Long otherUserId,
            @Argument String response) {
        User user = userService.getUserById(userId);
        Connection.ResponseStatus status;

        try {
            status = Connection.ResponseStatus.valueOf(response.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invaliud response value. Use ACCEPTED or DECLINED");
        }

        List<Connection> pending = new ArrayList<>();
        pending.addAll(connectionService.getPendingRecommendation(user));
        pending.addAll(connectionService.getOutstandRecommendationForUser(user));

        Connection target = pending.stream()
        .filter(c -> (c.getUser1().getId().equals(user.getId()) && c.getUser2().getId().equals(otherUserId)) || c.getUser2().getId().equals(user.getId()) && c.getUser1().getId().equals(otherUserId))
        .findFirst()
        .orElse(null);
            
        if (target == null) {
            throw new ResourceNotFoundException("Connection not found");
        }

        Connection updated = connectionService.updateResponse(target, user.getId(), status);

        //creating response object
        ConnectionResponse connectionResponse = new ConnectionResponse();
        connectionResponse.setMessage("Response recorded succesfully");
        connectionResponse.setConnectionStatus(updated.getStatus().toString());

        return connectionResponse;
    }

    @MutationMapping
    public ConnectionResponse disconnectFromUser(@Argument Long userId, @Argument Long otherUserId) {

        User user = userService.getUserById(userId);
        User otherUser = userService.getUserById(otherUserId);

        Optional<Connection> connectionOpt = connectionService.getConnection(user, otherUser);
        if(connectionOpt.isEmpty()) {
            throw new ResourceNotFoundException("Connection not found");
        }

        Connection connection = connectionOpt.get();
        if (connection.getStatus() != Connection.ConnectionStatus.CONNECTED) {
            throw new IllegalArgumentException("Cannot disconnect if not connected in the first place");
        }

        connectionService.updateResponse(connection, user.getId(), Connection.ResponseStatus.DECLINED);

        ConnectionResponse response = new ConnectionResponse();
        response.setMessage("Disconnected successfully");
        response.setConnectionStatus("DISCONNECTED");

        return response;
    }

    @QueryMapping
    public List<Conversation> conversations(@Argument Long userId) {
        User user = userService.getUserById(userId);
        UserDTO userDTO = new UserDTO(user.getId());
        return conversationService.getUserConversations(userDTO);
    }

    
    
}




