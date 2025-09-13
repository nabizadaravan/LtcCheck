package com.example.ltccheck;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class LtcCheckApplication {

	public static void main(String[] args) {
		SpringApplication.run(LtcCheckApplication.class, args);
	}

}
