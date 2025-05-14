package dev.kood.match_me.configuration;

import java.util.Arrays;
import java.util.Properties;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.PropertiesPropertySource;


@Configuration
public class GraphQLConfig {

    @Bean
    public CommandLineRunner enableDevModeIfFlagged(ConfigurableEnvironment environment) {
        return args -> {
            if (Arrays.asList(args).contains("-d")) {
                Properties props = new Properties();
                props.put("spring.graphql.graphiql.enabled", "true");
                environment.getPropertySources().addFirst(new PropertiesPropertySource("commandLineArgs", props));
                System.out.println("Dev mode enabled. GraphQL playground is available at /graphiql");
            }
        };
    }
    
}
