package com.example.graphql.resolvers;

import com.example.graphql.model.User;
import com.example.graphql.service.UserService;
import graphql.schema.DataFetchingEnvironment;
import graphql.kickstart.tools.GraphQLQueryResolver;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
public class UserQueryResolver implements GraphQLQueryResolver {

  private final UserService userService;

  public UserQueryResolver(UserService userService) {
    this.userService = userService;
  }

  public User getUser(Long id) {
    return userService.findById(id);
  }

  public List<User> getRecommendations() {
    return userService.getRecommendations();
  }

  public List<User> getConnections() {
    return userService.getConnections();
  }

  public User me(DataFetchingEnvironment env) {
    return userService.getAuthenticatedUser(env);
  }
}
