package com.ecommerce.service;

import com.ecommerce.model.Payment;
import com.ecommerce.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;

    public Map<String, Object> processPayment(String userId, String type, double amount,
                                               String description, String mockCardNumber,
                                               String orderId, String rentalId) {
        // Simulate payment logic
        boolean forcedFail = "4000000000000002".equals(mockCardNumber);
        boolean success = !forcedFail && new Random().nextDouble() > 0.05; // 95% success

        Payment payment = new Payment();
        payment.setUserId(userId);
        payment.setType(type);
        payment.setAmount(Math.round(amount * 100.0) / 100.0);
        payment.setDescription(description);
        payment.setOrderId(orderId);
        payment.setRentalId(rentalId);
        payment.setTransactionId(generateTransactionId());
        payment.setMockCardLast4(mockCardNumber != null ? mockCardNumber.substring(Math.max(0, mockCardNumber.length() - 4)) : "4242");
        payment.setMockCardBrand(detectCardBrand(mockCardNumber));
        payment.setStatus(success ? "success" : "failed");
        payment.setFailureReason(success ? "" : (forcedFail ? "Card declined by issuer" : "Gateway timeout"));

        Payment saved = paymentRepository.save(payment);
        return Map.of("success", success, "payment", saved,
                "transactionId", saved.getTransactionId(),
                "message", success ? "Payment successful" : saved.getFailureReason());
    }

    public Map<String, Object> processRefund(String paymentId, Double refundAmount) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new RuntimeException("Payment not found"));
        if (!"success".equals(payment.getStatus())) {
            throw new RuntimeException("Only successful payments can be refunded");
        }
        double amount = refundAmount != null ? refundAmount : payment.getAmount();
        if (amount > payment.getAmount()) throw new RuntimeException("Refund exceeds payment amount");

        payment.setStatus("refunded");
        payment.setRefundedAt(LocalDateTime.now());
        payment.setRefundAmount(amount);
        paymentRepository.save(payment);
        return Map.of("success", true, "payment", payment, "refundAmount", amount);
    }

    private String generateTransactionId() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        StringBuilder sb = new StringBuilder("TXN-");
        Random r = new Random();
        for (int i = 0; i < 10; i++) sb.append(chars.charAt(r.nextInt(chars.length())));
        return sb.toString();
    }

    private String detectCardBrand(String cardNumber) {
        if (cardNumber == null) return "Visa";
        if (cardNumber.startsWith("4")) return "Visa";
        if (cardNumber.startsWith("5")) return "Mastercard";
        if (cardNumber.startsWith("3")) return "Amex";
        if (cardNumber.startsWith("6")) return "Discover";
        return "Unknown";
    }
}
