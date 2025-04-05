package dev.kood.match_me.configuration;

import java.util.*;

import dev.kood.match_me.entities.User;

public class ScoreUtils {
  public static int matchingScore(User user1, User user2) {
    if (user1.getLikes() == null || user2.getLikes() == null) {
      return 0;
    }
    Set<String> interests1 = new HashSet<>(user1.getLikes());
    Set<String> interests2 = new HashSet<>(user2.getLikes());
    interests1.retainAll(interests2);
    return interests1.size();
  }

}
