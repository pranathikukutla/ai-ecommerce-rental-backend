package com.ecommerce.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.index.Indexed;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@Document(collection = "payments")
public class Payment {

    @Id
    private String id;

    private String userId;
    private String type; // purchase, rental, subscription

    private double amount;
    private String currency = "USD";

    @Indexed(unique = true)
    private String transactionId;
    private String gatewayName = "MockPayGateway";

    // success, failed, pending, refunded
    private String status = "pending";

    private String orderId;
    private String rentalId;

    private String mockCardLast4 = "4242";
    private String mockCardBrand = "Visa";

    private String description = "";
    private String failureReason = "";
    private LocalDateTime refundedAt;
    private double refundAmount = 0;

    @CreatedDate
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;
}
