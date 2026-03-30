package com.ecommerce.controller;

import com.ecommerce.dto.ApiResponse;
import com.ecommerce.dto.PaymentDto;
import com.ecommerce.model.Order;
import com.ecommerce.model.Payment;
import com.ecommerce.model.User;
import com.ecommerce.repository.PaymentRepository;
import com.ecommerce.service.OrderService;
import com.ecommerce.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final OrderService orderService;
    private final PaymentService paymentService;
    private final PaymentRepository paymentRepository;

    @PostMapping("/purchase")
    public ResponseEntity<ApiResponse<Map<String, Object>>> purchase(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody PaymentDto.PurchaseRequest req) {
        Map<String, Object> result = orderService.purchase(req, user);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(result, "Purchase successful! 🎉"));
    }

    @GetMapping("/my")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getMyPayments(
            @AuthenticationPrincipal User user,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int limit) {

        Page<Payment> result = paymentRepository.findByUserId(
                user.getId(), PageRequest.of(page - 1, limit, Sort.by("createdAt").descending()));

        return ResponseEntity.ok(ApiResponse.success(Map.of(
                "payments", result.getContent(),
                "pagination", Map.of("total", result.getTotalElements(), "page", page, "pages", result.getTotalPages())
        )));
    }

    @GetMapping("/orders/my")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getMyOrders(
            @AuthenticationPrincipal User user,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int limit) {

        Page<Order> result = orderService.getMyOrders(user.getId(), page, limit);
        return ResponseEntity.ok(ApiResponse.success(Map.of(
                "orders", result.getContent(),
                "pagination", Map.of("total", result.getTotalElements(), "page", page, "pages", result.getTotalPages())
        )));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Payment>> getPayment(
            @PathVariable String id,
            @AuthenticationPrincipal User user) {

        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Payment not found."));

        if (!payment.getUserId().equals(user.getId()) && !"admin".equals(user.getRole())) {
            throw new RuntimeException("Access denied.");
        }
        return ResponseEntity.ok(ApiResponse.success(payment));
    }

    @PostMapping("/{id}/refund")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> refund(
            @PathVariable String id,
            @RequestBody PaymentDto.RefundRequest req) {
        Map<String, Object> result = paymentService.processRefund(id, req.getRefundAmount());
        return ResponseEntity.ok(ApiResponse.success(result, "Refund processed."));
    }
}
