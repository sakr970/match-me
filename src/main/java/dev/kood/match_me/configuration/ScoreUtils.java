package dev.kood.match_me.configuration;

import java.util.*;

import dev.kood.match_me.entities.User;

public class ScoreUtils {
  public static int matchingScore(User user1, User user2) {
    if (user1.getInterests() == null || user2.getInterests() == null) {
      return 0;
    }
    Set<String> interests1 = new HashSet<>(user1.getInterests());
    Set<String> interests2 = new HashSet<>(user2.getInterests());
    interests1.retainAll(interests2);
    return interests1.size();
  }

}
