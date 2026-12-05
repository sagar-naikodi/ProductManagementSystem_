package com.example.productmanagement;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class ProductmanagementApplication {

	public static void main(String[] args) {
		SpringApplication app = new SpringApplication(ProductmanagementApplication.class);
		String mysqlHost = System.getenv("MYSQLHOST");
		if (mysqlHost != null && !mysqlHost.isBlank()) {
			app.setAdditionalProfiles("mysql");
		}
		app.run(args);
	}

}
