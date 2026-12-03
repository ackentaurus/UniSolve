package com.unisolve;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class UnisolveApiApplication {

	public static void main(String[] args) {
		SpringApplication.run(UnisolveApiApplication.class, args);
	}

}
