package dev.kood.match_me.graphql.resolver;

import org.springframework.graphql.data.method.annotation.SchemaMapping;
import org.springframework.stereotype.Controller;

import dev.kood.match_me.entities.User;
import dev.kood.match_me.DTO.UsersProfileDTO;
import dev.kood.match_me.DTO.UsersBioDTO;

@Controller
public class UserResolver {

  @SchemaMapping(typeName = "User", field = "bio")
  public UsersBioDTO getBio(User user) {
    return new UsersBioDTO(user.getId(), user.getLikes());
  }

  @SchemaMapping(typeName = "User", field = "profile")
  public UsersProfileDTO getProfile(User user) {
    return new UsersProfileDTO(user.getId(), user.getBio());
  }

}
