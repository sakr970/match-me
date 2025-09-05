package dev.kood.match_me.graphql.resolver;

import java.util.concurrent.CompletableFuture;

import org.dataloader.DataLoader;
import org.springframework.graphql.data.method.annotation.SchemaMapping;
import org.springframework.stereotype.Controller;

import dev.kood.match_me.DTO.UserProfileDTO;
import dev.kood.match_me.entities.User;
import graphql.schema.DataFetchingEnvironment;

@Controller
public class ProfileResolver {

  @SchemaMapping(typeName = "Profile", field = "user")
  public CompletableFuture<User> user(UserProfileDTO profile, DataFetchingEnvironment env) {
    DataLoader<Long, User> dataLoader = env.getDataLoader("userDataLoader");
    return dataLoader.load(profile.getUser().getId());
  }

}
