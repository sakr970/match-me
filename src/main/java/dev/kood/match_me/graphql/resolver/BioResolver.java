package dev.kood.match_me.graphql.resolver;

import java.util.concurrent.CompletableFuture;

import org.dataloader.DataLoader;
import org.springframework.graphql.data.method.annotation.SchemaMapping;
import org.springframework.stereotype.Controller;

import dev.kood.match_me.DTO.UserBioDTO;
import dev.kood.match_me.entities.User;
import graphql.schema.DataFetchingEnvironment;

@Controller
public class BioResolver {

  @SchemaMapping(typeName = "Bio", field = "user")
  public CompletableFuture<User> user(UserBioDTO bio, DataFetchingEnvironment env) {
    DataLoader<Long, User> dataLoader = env.getDataLoader("userDataLoader");
    return dataLoader.load(bio.getUser().getId());
  }
}
