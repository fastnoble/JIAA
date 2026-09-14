package com.benjamin.jiaa.jiaa;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.kafka.annotation.EnableKafka;

import jakarta.annotation.PostConstruct;

@SpringBootApplication
@EnableKafka 
public class JiaaApplication {
	private static final Logger log = LoggerFactory.getLogger(JiaaApplication.class);

	public static void main(String[] args) {
		SpringApplication.run(JiaaApplication.class, args);
	}

	@PostConstruct
	public void init() {
    	log.info("JIAA fully initialized.");
	}
}
