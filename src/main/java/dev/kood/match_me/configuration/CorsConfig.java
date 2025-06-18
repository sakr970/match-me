package dev.kood.match_me.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

@Configuration
@EnableWebSecurity
public class CorsConfig {
  @Bean
  public CorsFilter corsFilter() {
    CorsConfiguration config = new CorsConfiguration();
    config.addAllowedOriginPattern("*"); // Allow all origins
    config.addAllowedMethod("*"); // Allow all HTTP methods
    config.addAllowedHeader("*"); // Allow all headers
    config.setAllowCredentials(true); // Allow credentials (cookies, authorization headers, etc.)

    UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
    source.registerCorsConfiguration("/**", config); // Apply CORS configuration to all paths
    return new CorsFilter(source);
  }
}
