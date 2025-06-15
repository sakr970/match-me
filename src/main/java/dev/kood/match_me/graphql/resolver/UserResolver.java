package dev.kood.match_me.graphql.resolver;

import org.springframework.graphql.data.method.annotation.SchemaMapping;
import org.springframework.stereotype.Controller;

import dev.kood.match_me.entities.User;
import dev.kood.match_me.DTO.UserProfileDTO;
import dev.kood.match_me.DTO.UserBioDTO;

@Controller
public class UserResolver {

  @SchemaMapping(typeName = "User", field = "bio")
  public UserBioDTO getBio(User user) {
    return new UserBioDTO(user.getId(), user.getLikes(), user.getAbout(), user);
  }

  @SchemaMapping(typeName = "User", field = "profile")
  public UserProfileDTO getProfile(User user) {
    return new UserProfileDTO(user.getId(), user.getProfilePicture(), user.getCity(), user.getRadius(), user);
  }

}
