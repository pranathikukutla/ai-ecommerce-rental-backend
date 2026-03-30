package com.ecommerce.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class HomeController {

    @GetMapping("/")
    public Map<String, Object> home() {
        return Map.of(
                "success", true,
                "message", "AI E-Commerce Rental API is running 🚀",
                "version", "1.0.0",
                "language", "Java Spring Boot"
        );
    }

    @GetMapping("/api/v1")
    public Map<String, Object> apiInfo() {
        return Map.of(
                "success", true,
                "message", "Welcome to AI E-Commerce Rental API",
                "endpoints", Map.of(
                        "auth", "/api/v1/auth",
                        "products", "/api/v1/products",
                        "rentals", "/api/v1/rentals",
                        "ai", "/api/v1/ai",
                        "payments", "/api/v1/payments",
                        "admin", "/api/v1/admin",
                        "loyalty", "/api/v1/loyalty",
                        "subscription", "/api/v1/subscription",
                        "sustainability", "/api/v1/sustainability",
                        "wishlist", "/api/v1/wishlist"
                )
        );
    }
}
