package com.ecommerce;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class AiEcommerceApplication {
    public static void main(String[] args) {
        SpringApplication.run(AiEcommerceApplication.class, args);
        System.out.println("🚀 AI E-Commerce Rental API is running on http://localhost:8080");
    }
}
