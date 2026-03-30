package com.ecommerce.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@Document(collection = "loyaltytransactions")
public class LoyaltyTransaction {

    @Id
    private String id;

    private String userId;
    // earned_purchase, earned_rental, earned_referral, earned_subscription, redeemed, bonus
    private String type;
    private int points;
    private String description;
    private String referenceId;
    private int balanceAfter;
    private LocalDateTime expiresAt;

    @CreatedDate
    private LocalDateTime createdAt;
}
