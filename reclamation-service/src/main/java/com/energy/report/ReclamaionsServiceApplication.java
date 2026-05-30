package com.energy.report;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class ReclamaionsServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(ReclamaionsServiceApplication.class, args);
	}

}
