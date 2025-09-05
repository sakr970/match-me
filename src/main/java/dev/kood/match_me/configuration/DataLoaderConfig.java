package dev.kood.match_me.configuration;

import java.util.concurrent.CompletableFuture;

import org.dataloader.BatchLoader;
import org.dataloader.DataLoader;
import org.dataloader.DataLoaderRegistry;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import dev.kood.match_me.entities.User;
import dev.kood.match_me.service.UserService;

@Configuration
public class DataLoaderConfig {

  @Bean
  public DataLoaderRegistry dataLoaderRegistry(UserService userService) {
    DataLoaderRegistry registry = new DataLoaderRegistry();

    BatchLoader<Long, User> userBatchLoader = ids -> CompletableFuture
        .supplyAsync(() -> userService.getUsersByIds(ids));

    registry.register("userDataLoader", DataLoader.newDataLoader(userBatchLoader));
    return registry;
  }
}
