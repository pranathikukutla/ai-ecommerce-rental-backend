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
@Document(collection = "users")
public class User {

    @Id
    private String id;

    private String name;

    @Indexed(unique = true)
    private String email;

    private String password;

    private String role = "user"; // guest, user, premium, admin

    private String avatar = "";
    private String phone = "";

    private Address address = new Address();

    // Premium
    private boolean isPremium = false;
    private LocalDateTime premiumExpiresAt;
    private boolean premiumBadge = false;

    // Loyalty
    private int loyaltyPoints = 0;
    private int totalPointsEarned = 0;
    private String loyaltyTier = "silver"; // silver, gold, platinum

    // Referral
    @Indexed(unique = true)
    private String referralCode;
    private String referredBy;
    private int referralCount = 0;

    // Stats
    private int totalPurchases = 0;
    private int totalRentals = 0;
    private double totalSpent = 0.0;

    private boolean isActive = true;
    private LocalDateTime lastLogin;

    @CreatedDate
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;

    @Data
    @NoArgsConstructor
    public static class Address {
        private String street = "";
        private String city = "";
        private String state = "";
        private String country = "";
        private String zip = "";
    }

    public void updateLoyaltyTier() {
        if (this.loyaltyPoints >= 2000) this.loyaltyTier = "platinum";
        else if (this.loyaltyPoints >= 500) this.loyaltyTier = "gold";
        else this.loyaltyTier = "silver";
    }

    public boolean checkPremiumStatus() {
        if (isPremium && premiumExpiresAt != null && LocalDateTime.now().isAfter(premiumExpiresAt)) {
            this.isPremium = false;
            this.role = "user";
            this.premiumBadge = false;
        }
        return isPremium;
    }
}
