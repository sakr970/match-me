package dev.kood.match_me.configuration;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.env.EnvironmentPostProcessor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.PropertiesPropertySource;


@Configuration
public class GraphQLConfig implements EnvironmentPostProcessor{

    @Override
    public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
        String[] args = environment.getProperty("nonOptionArgs", String[].class, new String[0]);

        for (String arg : args) {
            if ("-d".equals(arg)) {
                Properties props = new Properties();
                props.put("spring.graphql.graphiql.enabled", "true");
                environment.getPropertySources().addFirst(new PropertiesPropertySource("devModeConfig", props));
                System.out.println("Dev mode enabled. GraphQL playground is available at /graphiql");
                break;
            }
        }
    }
    
}
