package com.kyi.llmresilience;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.retry.annotation.EnableRetry;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableRetry
public class LlmResilienceApplication {

	public static void main(String[] args) {
		SpringApplication.run(LlmResilienceApplication.class, args);
	}
}