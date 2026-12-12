package com.sp.springaievaluator;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.retry.annotation.EnableRetry;

@SpringBootApplication
@EnableRetry
public class SpringaievaluatorApplication {

	public static void main(String[] args) {
		SpringApplication.run(SpringaievaluatorApplication.class, args);
	}

}
