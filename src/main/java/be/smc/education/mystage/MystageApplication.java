package be.smc.education.mystage;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class MystageApplication {

	public static void main(String[] args) {
		SpringApplication.run(MystageApplication.class, args);
	}

}
