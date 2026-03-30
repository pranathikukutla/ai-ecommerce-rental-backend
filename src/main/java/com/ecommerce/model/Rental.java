package com.ecommerce.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

@Data
@NoArgsConstructor
@Document(collection = "rentals")
public class Rental {

    @Id
    private String id;

    private String userId;
    private String productId;
    private int quantity = 1;

    // Dates
    private LocalDateTime startDate;
    private LocalDateTime expectedReturnDate;
    private LocalDateTime actualReturnDate;
    private int durationDays;

    // Pricing
    private double dailyRate;
    private double baseFee;
    private double discountApplied = 0;
    private double discountAmount = 0;
    private double totalRentalFee;
    private double lateFee = 0;
    private double finalAmount;

    // Status: pending, active, returned, overdue, cancelled
    private String status = "pending";

    // Return condition: excellent, good, fair, damaged
    private String conditionOnReturn;
    private String damageNotes = "";

    private String paymentId;
    private boolean isAiRecommended = false;
    private String aiRecommendationReason = "";

    @CreatedDate
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;

    public long getDaysOverdue() {
        if ("returned".equals(status) || expectedReturnDate == null) return 0;
        long days = ChronoUnit.DAYS.between(expectedReturnDate, LocalDateTime.now());
        return Math.max(0, days);
    }
}
