package com.ecommerce.controller;

import com.ecommerce.dto.ApiResponse;
import com.ecommerce.dto.RentalDto;
import com.ecommerce.model.Rental;
import com.ecommerce.model.User;
import com.ecommerce.service.RentalService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/rentals")
@RequiredArgsConstructor
public class RentalController {

    private final RentalService rentalService;

    @GetMapping("/recommend")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getRecommendation(
            @RequestParam String category,
            @RequestParam(required = false) String occasion) {
        Map<String, Object> rec = rentalService.getRentalRecommendation(category, occasion);
        return ResponseEntity.ok(ApiResponse.success(Map.of("recommendation", rec)));
    }

    @GetMapping("/overdue")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getOverdueRentals() {
        List<Rental> overdue = rentalService.getOverdueRentals();
        return ResponseEntity.ok(ApiResponse.success(Map.of("count", overdue.size(), "rentals", overdue)));
    }

    @GetMapping("/my")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getMyRentals(
            @AuthenticationPrincipal User user,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int limit) {

        Page<Rental> result = rentalService.getMyRentals(user.getId(), status, page, limit);
        return ResponseEntity.ok(ApiResponse.success(Map.of(
                "rentals", result.getContent(),
                "pagination", Map.of("total", result.getTotalElements(), "page", page, "pages", result.getTotalPages())
        )));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Map<String, Object>>> createRental(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody RentalDto.CreateRequest req) {
        Map<String, Object> result = rentalService.createRental(req, user);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(result, "Rental created successfully!"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Rental>> getRental(
            @PathVariable String id,
            @AuthenticationPrincipal User user) {
        boolean isAdmin = "admin".equals(user.getRole());
        Rental rental = rentalService.getRental(id, user.getId(), isAdmin);
        return ResponseEntity.ok(ApiResponse.success(rental));
    }

    @PutMapping("/{id}/return")
    public ResponseEntity<ApiResponse<Map<String, Object>>> returnRental(
            @PathVariable String id,
            @AuthenticationPrincipal User user,
            @Valid @RequestBody RentalDto.ReturnRequest req) {
        Map<String, Object> result = rentalService.returnRental(id, req, user.getId());
        return ResponseEntity.ok(ApiResponse.success(result, "Item returned successfully."));
    }
}
