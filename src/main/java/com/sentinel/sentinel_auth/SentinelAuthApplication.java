package com.sentinel.sentinel_auth;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration;

@SpringBootApplication(exclude = {DataSourceAutoConfiguration.class})
public class SentinelAuthApplication {

	public static void main(String[] args) {
		SpringApplication.run(SentinelAuthApplication.class, args);
	}

}
