package dev.kood.match_me.configuration;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Base64;

public class PictureConv {

  private static final String PROFILE_PICTURE_DIR = "src/main/resources/static/profile_pictures/";
  private static final String DEFAULT_PICTURE = "src/main/resources/static/default.png";

  // Static method so you can call it without instantiating PictureConv
  public static String getProfilePictureBase64(String filename) {
    try {
      byte[] imageBytes;
      if (filename != null && !filename.isEmpty()) {
        imageBytes = Files.readAllBytes(Paths.get(PROFILE_PICTURE_DIR + filename));
      } else {
        imageBytes = Files.readAllBytes(Paths.get(DEFAULT_PICTURE));
      }
      return Base64.getEncoder().encodeToString(imageBytes);
    } catch (IOException e) {
      e.printStackTrace();
      return null;
    }
  }
}
