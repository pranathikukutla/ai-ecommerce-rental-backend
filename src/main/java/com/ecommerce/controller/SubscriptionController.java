package com.ecommerce.controller;

import com.ecommerce.dto.AiDto;
import com.ecommerce.dto.ApiResponse;
import com.ecommerce.model.User;
import com.ecommerce.service.SubscriptionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/subscription")
@RequiredArgsConstructor
public class SubscriptionController {

    private final SubscriptionService subscriptionService;

    @GetMapping("/status")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getStatus(
            @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(ApiResponse.success(subscriptionService.getStatus(user)));
    }

    @PostMapping("/subscribe")
    public ResponseEntity<ApiResponse<Map<String, Object>>> subscribe(
            @AuthenticationPrincipal User user,
            @RequestBody(required = false) AiDto.SubscribeRequest req) {
        String card = req != null ? req.getMockCardNumber() : "4242424242424242";
        Map<String, Object> result = subscriptionService.subscribe(user, card);
        return ResponseEntity.ok(ApiResponse.success(result, "Welcome to Premium! 🌟"));
    }

    @PostMapping("/cancel")
    public ResponseEntity<ApiResponse<Void>> cancel(@AuthenticationPrincipal User user) {
        subscriptionService.cancel(user);
        return ResponseEntity.ok(ApiResponse.success(null, "Premium subscription cancelled."));
    }
}
