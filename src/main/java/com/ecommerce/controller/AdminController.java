package com.ecommerce.controller;

import com.ecommerce.dto.ApiResponse;
import com.ecommerce.model.*;
import com.ecommerce.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final RentalRepository rentalRepository;
    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;
    private final AiChatHistoryRepository aiChatHistoryRepository;

    // ── Dashboard ─────────────────────────────────────────────────────────────
    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getDashboard() {
        long totalUsers = userRepository.countByIsActiveTrue();
        long premiumUsers = userRepository.countByIsPremiumTrue();
        long totalProducts = productRepository.countByIsActiveTrue();
        long totalRentals = rentalRepository.count();
        long overdueRentals = rentalRepository.countByStatus("overdue");
        long successPayments = paymentRepository.countByStatus("success");
        long totalOrders = orderRepository.count();

        return ResponseEntity.ok(ApiResponse.success(Map.of(
                "stats", Map.of(
                        "totalUsers", totalUsers,
                        "premiumUsers", premiumUsers,
                        "totalProducts", totalProducts,
                        "totalRentals", totalRentals,
                        "overdueRentals", overdueRentals,
                        "successfulPayments", successPayments,
                        "totalOrders", totalOrders
                )
        )));
    }

    // ── Users ────────────────────────────────────────────────────────────────
    @GetMapping("/users")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getAllUsers(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int limit) {

        Page<User> result = userRepository.findAll(
                PageRequest.of(page - 1, limit, Sort.by("createdAt").descending()));

        return ResponseEntity.ok(ApiResponse.success(Map.of(
                "users", result.getContent(),
                "pagination", Map.of("total", result.getTotalElements(), "page", page, "pages", result.getTotalPages())
        )));
    }

    @GetMapping("/users/{id}")
    public ResponseEntity<ApiResponse<User>> getUser(@PathVariable String id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found."));
        return ResponseEntity.ok(ApiResponse.success(user));
    }

    @PutMapping("/users/{id}")
    public ResponseEntity<ApiResponse<User>> updateUser(
            @PathVariable String id,
            @RequestBody Map<String, Object> updates) {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found."));

        if (updates.containsKey("role")) user.setRole((String) updates.get("role"));
        if (updates.containsKey("isActive")) user.setActive((Boolean) updates.get("isActive"));
        if (updates.containsKey("isPremium")) user.setPremium((Boolean) updates.get("isPremium"));
        if (updates.containsKey("loyaltyPoints")) user.setLoyaltyPoints((Integer) updates.get("loyaltyPoints"));
        if (updates.containsKey("loyaltyTier")) user.setLoyaltyTier((String) updates.get("loyaltyTier"));

        userRepository.save(user);
        return ResponseEntity.ok(ApiResponse.success(user, "User updated."));
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<ApiResponse<Void>> deactivateUser(@PathVariable String id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found."));
        user.setActive(false);
        userRepository.save(user);
        return ResponseEntity.ok(ApiResponse.success(null, "User deactivated."));
    }

    // ── Products ──────────────────────────────────────────────────────────────
    @GetMapping("/products")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getAllProducts(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int limit) {

        Page<Product> result = productRepository.findAll(
                PageRequest.of(page - 1, limit, Sort.by("createdAt").descending()));

        return ResponseEntity.ok(ApiResponse.success(Map.of(
                "products", result.getContent(),
                "pagination", Map.of("total", result.getTotalElements(), "page", page, "pages", result.getTotalPages())
        )));
    }

    // ── Rentals ───────────────────────────────────────────────────────────────
    @GetMapping("/rentals")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getAllRentals(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int limit) {

        Page<Rental> result = status != null
                ? rentalRepository.findAll(PageRequest.of(page - 1, limit, Sort.by("createdAt").descending()))
                : rentalRepository.findAll(PageRequest.of(page - 1, limit, Sort.by("createdAt").descending()));

        return ResponseEntity.ok(ApiResponse.success(Map.of(
                "rentals", result.getContent(),
                "pagination", Map.of("total", result.getTotalElements(), "page", page, "pages", result.getTotalPages())
        )));
    }

    // ── Payments ──────────────────────────────────────────────────────────────
    @GetMapping("/payments")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getAllPayments(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int limit) {

        Page<Payment> result = paymentRepository.findAll(
                PageRequest.of(page - 1, limit, Sort.by("createdAt").descending()));

        return ResponseEntity.ok(ApiResponse.success(Map.of(
                "payments", result.getContent(),
                "pagination", Map.of("total", result.getTotalElements(), "page", page, "pages", result.getTotalPages())
        )));
    }

    // ── AI Analytics ──────────────────────────────────────────────────────────
    @GetMapping("/ai-analytics")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getAiAnalytics() {
        long chatCount = aiChatHistoryRepository.countByFeatureType("chatbot");
        long styleCount = aiChatHistoryRepository.countByFeatureType("style_recommendation");
        long sizeCount = aiChatHistoryRepository.countByFeatureType("size_predictor");

        return ResponseEntity.ok(ApiResponse.success(Map.of(
                "usage", Map.of("chatbot", chatCount, "styleRecommendation", styleCount, "sizePredictor", sizeCount)
        )));
    }
}
