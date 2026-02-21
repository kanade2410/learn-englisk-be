package com.example.lean_englisk;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class LeanEngliskApplication {

	public static void main(String[] args) {
		SpringApplication.run(LeanEngliskApplication.class, args);
	}

}
