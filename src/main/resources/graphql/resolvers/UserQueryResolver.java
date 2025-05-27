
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
