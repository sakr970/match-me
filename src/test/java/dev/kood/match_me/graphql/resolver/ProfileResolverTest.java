package dev.kood.match_me.graphql.resolver;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

import java.util.concurrent.CompletableFuture;

import org.dataloader.BatchLoader;
import org.dataloader.DataLoader;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import dev.kood.match_me.DTO.UserProfileDTO;
import dev.kood.match_me.entities.User;
import graphql.schema.DataFetchingEnvironment;

public class ProfileResolverTest {

    @Test
    public void testProfileResolverUsesDataLoader() throws Exception {
        // create a sample user
        User user = new User();
        user.setId(42L);
        user.setUsername("tester");

        // batch loader that returns the same user for any id
        BatchLoader<Long, User> batchLoader = ids -> CompletableFuture.supplyAsync(() -> {
            return ids.stream().map(id -> user).toList();
        });

    @SuppressWarnings({"deprecation"})
    DataLoader<Long, User> dataLoader = DataLoader.newDataLoader(batchLoader);

    // mock DataFetchingEnvironment to return our dataLoader
    DataFetchingEnvironment env = Mockito.mock(DataFetchingEnvironment.class);
    @SuppressWarnings("unchecked")
    DataLoader rawLoader = (DataLoader) dataLoader;
    when(env.getDataLoader("userDataLoader")).thenReturn(rawLoader);

        UserProfileDTO dto = new UserProfileDTO(1L, "pic", "city", 10.0, user);

        ProfileResolver resolver = new ProfileResolver();
        CompletableFuture<User> resultFuture = resolver.user(dto, env);

        // trigger DataLoader dispatch
        dataLoader.dispatch();

        User result = resultFuture.get();
        assertEquals(42L, result.getId());
        assertEquals("tester", result.getUsername());
    }

}
