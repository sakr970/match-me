package dev.kood.match_me.configuration;

import org.springframework.graphql.server.WebGraphQlInterceptor;
import org.springframework.graphql.server.WebGraphQlRequest;
import org.springframework.graphql.server.WebGraphQlResponse;
import org.springframework.stereotype.Component;

import reactor.core.publisher.Mono;

@Component
public class GraphQLAuthInterceptor implements WebGraphQlInterceptor {
  @Override
  public Mono<WebGraphQlResponse> intercept(WebGraphQlRequest request, Chain chain) {
    String authHeader = request.getHeaders().getFirst("Authorization");
    if (authHeader != null) {
      request.configureExecutionInput((executionInput, builder) -> builder
          .graphQLContext(contextBuilder -> contextBuilder.put("Authorization", authHeader)).build());
    }
    return chain.next(request);
  }

}
