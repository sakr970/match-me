package dev.kood.match_me.controller.graphql;

import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.graphql.data.method.annotation.SchemaMapping;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;

import dev.kood.match_me.entities.User;
import dev.kood.match_me.service.ConnectionService;
import dev.kood.match_me.service.UserService;

@Controller
public class GraphQLController {
    private final UserService userService;
    private final ConnectionService connectionService;

    public GraphQLController(UserService userService, ConnectionService connectionService) {
        this.userService = userService;
        this.connectionService = connectionService;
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
        return new Bio(user.getId(), user.getBio(), user);
    }

    @SchemaMapping(typeName = "User")
    public Profile profile(User user) {
        return new Profile(user.getId(), user.getBio(), user.getCity(), user);
    }

}
