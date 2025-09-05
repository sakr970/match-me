package dev.kood.match_me.graphql;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.ContextValue;
import org.springframework.graphql.data.method.annotation.QueryMapping;

import dev.kood.match_me.DTO.UserBioDTO;
import dev.kood.match_me.DTO.UserProfileDTO;
import dev.kood.match_me.entities.User;
import dev.kood.match_me.service.ConnectionService;
import dev.kood.match_me.service.UserService;
import dev.kood.match_me.configuration.JwtUtil;

@Controller
public class Query {

  @Autowired
  private UserService userService;

  @Autowired
  private ConnectionService connectionService;

  @Autowired
  private JwtUtil jwtUtil;

  @QueryMapping
  public User user(@Argument Long id) {
    return userService.getUserById(id);
  }

  @QueryMapping
  public UserBioDTO bio(@Argument Long id) {
    User user = userService.getUserById(id);
    return new UserBioDTO(user.getId(), user.getLikes(), user.getAbout(), user);
  }

  @QueryMapping
  public UserProfileDTO profile(@Argument Long id) {
    User user = userService.getUserById(id);
    return new UserProfileDTO(user.getId(), user.getProfilePicture(), user.getCity(), user.getRadius(), user);
  }

  // me: User
  @QueryMapping
  public User me(@ContextValue("Authorization") String token) {
    User user = getCurrentUser(token);
    return userService.getUserById(user.getId());
  }

  // myBio: Bio
  @QueryMapping
  public UserBioDTO myBio(@ContextValue("Authorization") String token) {
    User user = getCurrentUser(token);
    return new UserBioDTO(user.getId(), user.getLikes(), user.getAbout(), user);
  }

  // myProfile: Profile
  @QueryMapping
  public UserProfileDTO myProfile(@ContextValue("Authorization") String token) {
    User user = getCurrentUser(token);
    return new UserProfileDTO(user.getId(), user.getProfilePicture(), user.getCity(), user.getRadius(), user);
  }

  @QueryMapping
  public List<User> recommendations(@ContextValue("Authorization") String token) {
    User user = getCurrentUser(token);
    return connectionService.getRecommendationDTO(user)
        .stream()
        .map(dto -> userService.getUserById(dto.getUserId()))
        .toList();
  }

  @QueryMapping
  public List<User> outstanding(@ContextValue("Authorization") String token) {
    User user = getCurrentUser(token);
    return connectionService.getOutstandingDTO(user)
        .stream()
        .map(dto -> userService.getUserById(dto.getUserId()))
        .toList();
  }

  @QueryMapping
  public List<User> connections(@ContextValue("Authorization") String token) {
    User user = getCurrentUser(token);
    return connectionService.getConnectionsDTO(user)
        .stream()
        .map(dto -> userService.getUserById(dto.getUserId()))
        .toList();
  }

  private User getCurrentUser(String token) {
    if (token == null || !token.startsWith("Bearer ")) {
      throw new RuntimeException("Missing or invalid Authorization header");
    }
    String jwtToken = token.replace("Bearer ", "");
    Long id = jwtUtil.extractUserId(jwtToken);
    User user = userService.getUserById(id);
    if (user == null) {
      throw new RuntimeException("User not found");
    }
    return user;
  }
}