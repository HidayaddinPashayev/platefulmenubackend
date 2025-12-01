package com.Plateful.Plateful;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "com.Plateful.Plateful")
public class PlatefulApplication {

	public static void main(String[] args) {
		SpringApplication.run(PlatefulApplication.class, args);
	}

}
