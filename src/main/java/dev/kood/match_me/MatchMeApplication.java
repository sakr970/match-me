package dev.kood.match_me;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.RestController;

@SpringBootApplication
@RestController
public class MatchMeApplication {

	public static void main(String[] args) {
		SpringApplication.run(MatchMeApplication.class, args);
	}

}
