package dev.kood.match_me.graphql;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.ContextValue;
import org.springframework.graphql.data.method.annotation.QueryMapping;

import dev.kood.match_me.DTO.UsersBioDTO;
import dev.kood.match_me.DTO.UsersProfileDTO;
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
  public UsersBioDTO bio(@Argument Long id) {
    User user = userService.getUserById(id);
    return new UsersBioDTO(user.getId(), user.getLikes());
  }

  @QueryMapping
  public UsersProfileDTO profile(@Argument Long id) {
    User user = userService.getUserById(id);
    return new UsersProfileDTO(user.getId(), user.getBio());
  }

  // me: User
  @QueryMapping
  public User me(@ContextValue("Authorization") String token) {
    User user = getCurrentUser(token);
    return userService.getUserById(user.getId());
  }

  // myBio: Bio
  @QueryMapping
  public UsersBioDTO myBio(@ContextValue("Authorization") String token) {
    User user = getCurrentUser(token);
    return new UsersBioDTO(user.getId(), user.getLikes());
  }

  // myProfile: Profile
  @QueryMapping
  public UsersProfileDTO myProfile(@ContextValue("Authorization") String token) {
    User user = getCurrentUser(token);
    return new UsersProfileDTO(user.getId(), user.getBio());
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
    String jwtToken = token.replace("Bearer ", "");
    String email = jwtUtil.extractEmail(jwtToken);
    return userService.getUserByEmail(email);
  }
}