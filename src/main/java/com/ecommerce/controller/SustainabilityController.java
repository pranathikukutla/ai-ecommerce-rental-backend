package com.ecommerce.controller;

import com.ecommerce.dto.ApiResponse;
import com.ecommerce.model.Product;
import com.ecommerce.repository.ProductRepository;
import com.ecommerce.repository.RentalRepository;
import com.ecommerce.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/sustainability")
@RequiredArgsConstructor
public class SustainabilityController {

    private final RentalRepository rentalRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    @GetMapping("/analytics")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getAnalytics() {
        long totalRentals = rentalRepository.count();
        long activeRentals = rentalRepository.countByStatus("active");
        long totalUsers = userRepository.countByIsActiveTrue();

        int sustainabilityScore = (int) Math.min(100, totalRentals);
        double co2Saved = totalRentals * 2.5;

        return ResponseEntity.ok(ApiResponse.success(Map.of(
                "summary", Map.of(
                        "totalRentals", totalRentals,
                        "activeRentals", activeRentals,
                        "totalUsers", totalUsers,
                        "sustainabilityScore", sustainabilityScore + "/100",
                        "estimatedCo2SavedKg", co2Saved,
                        "message", "Every rental reduces fashion waste. Thank you for renting! 🌱"
                )
        )));
    }

    @GetMapping("/inventory-alerts")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getInventoryAlerts() {
        List<Product> lowStock = productRepository.findByIsActiveTrueAndStockLessThanEqual(5);
        List<Product> outOfStock = productRepository.findByIsActiveTrueAndStockEquals(0);
        return ResponseEntity.ok(ApiResponse.success(Map.of(
                "lowStockThreshold", 5,
                "lowStockCount", lowStock.size(),
                "outOfStockCount", outOfStock.size(),
                "lowStockProducts", lowStock,
                "outOfStockProducts", outOfStock
        )));
    }

    @GetMapping("/score/{productId}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getProductScore(@PathVariable String productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found."));

        long rentalCount = rentalRepository.count();
        int score = (int) Math.min(100, product.getSustainabilityScore() + rentalCount * 5);
        String rating = score >= 80 ? "Excellent ♻️" : score >= 50 ? "Good 🌿" : "Fair 🌱";

        return ResponseEntity.ok(ApiResponse.success(Map.of(
                "product", product.getName(),
                "baseScore", product.getSustainabilityScore(),
                "finalScore", score,
                "rating", rating
        )));
    }

    @GetMapping("/rental-analytics")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getRentalAnalytics() {
        long total = rentalRepository.count();
        long active = rentalRepository.countByStatus("active");
        long returned = rentalRepository.countByStatus("returned");
        long overdue = rentalRepository.countByStatus("overdue");

        return ResponseEntity.ok(ApiResponse.success(Map.of(
                "total", total, "active", active, "returned", returned, "overdue", overdue
        )));
    }
}
