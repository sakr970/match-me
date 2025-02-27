package dev.kood.match_me.configuration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
@SpringBootTest
public class AppConfigTest {
    @Autowired
    private BCryptPasswordEncoder bCryptPasswordEncoder;

    @Test
    void contextLoads() {
        // Verifies that the application context loads without errors
        assertThat(bCryptPasswordEncoder).isNotNull();
    }

    @Test
    void bCryptPasswordEncoder_ShouldEncodePassword() {
        // Arrange
        String rawPassword = "mySecret123";

        // Act
        String encodedPassword = bCryptPasswordEncoder.encode(rawPassword);

        // Assert
        assertThat(encodedPassword).isNotEqualTo(rawPassword); // Password should be hashed
        assertThat(bCryptPasswordEncoder.matches(rawPassword, encodedPassword)).isTrue(); // Should match the raw password
    }
}
