package dev.kood.match_me.graphql.resolver;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.reactivestreams.Publisher;

import org.springframework.stereotype.Controller;
import org.springframework.graphql.data.method.annotation.SubscriptionMapping;
import org.springframework.graphql.data.method.annotation.Argument;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;

@Controller
public class SubscriptionResolver {
  private final Map<Long, Sinks.Many<UserStatusChanged>> userStatusSinks = new ConcurrentHashMap<>();
  private final Map<Long, Sinks.Many<ConnectionStatusChanged>> connectionStatusSinks = new ConcurrentHashMap<>();

  // User status change subscription
  @SubscriptionMapping
  public Publisher<UserStatusChanged> userStatusChanged(@Argument Long userId) {
    Sinks.Many<UserStatusChanged> sink = userStatusSinks.computeIfAbsent(userId,
        id -> Sinks.many().multicast().onBackpressureBuffer());
    return sink.asFlux();
  }

  // Connection Status Updates
  @SubscriptionMapping
  public Publisher<ConnectionStatusChanged> connectionStatusChanged(@Argument Long userId) {
    Sinks.Many<ConnectionStatusChanged> sink = connectionStatusSinks.computeIfAbsent(userId,
        id -> Sinks.many().multicast().onBackpressureBuffer());
    return sink.asFlux();
  }

  // publish user status from service layer
  public void publishUserStatusChanged(Long userId, String status) {
    userStatusSinks.computeIfAbsent(userId, id -> Sinks.many().multicast().onBackpressureBuffer())
        .tryEmitNext(new UserStatusChanged(userId, status));
  }

  // publish connection status from service layer
  public void publishConnectionStatusChanged(Long userId, String status) {
    connectionStatusSinks.computeIfAbsent(userId, id -> Sinks.many().multicast().onBackpressureBuffer())
        .tryEmitNext(new ConnectionStatusChanged(userId, status));
  }

  // DTOs for subscription events
  public record UserStatusChanged(Long userId, String status) {
  }

  public record ConnectionStatusChanged(Long userId, String status) {
  }

  @SubscriptionMapping
  public Publisher<String> ping() {
    return Flux.interval(Duration.ofSeconds(1)).map(i -> "pong " + i);
  }

}
