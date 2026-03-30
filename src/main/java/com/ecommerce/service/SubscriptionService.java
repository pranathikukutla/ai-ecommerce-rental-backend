package com.ecommerce.service;

import com.ecommerce.model.Payment;
import com.ecommerce.model.User;
import com.ecommerce.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class SubscriptionService {

    private final UserRepository userRepository;
    private final PaymentService paymentService;
    private final LoyaltyService loyaltyService;

    private static final double YEARLY_PRICE = 99.99;
    private static final int DURATION_DAYS = 365;

    public Map<String, Object> subscribe(User user, String mockCardNumber) {
        if (user.isPremium() && user.getPremiumExpiresAt() != null
                && user.getPremiumExpiresAt().isAfter(LocalDateTime.now())) {
            long daysLeft = ChronoUnit.DAYS.between(LocalDateTime.now(), user.getPremiumExpiresAt());
            throw new RuntimeException("Already Premium. " + daysLeft + " days remaining.");
        }

        Map<String, Object> payResult = paymentService.processPayment(
                user.getId(), "subscription", YEARLY_PRICE,
                "Yearly Premium Subscription",
                mockCardNumber != null ? mockCardNumber : "4242424242424242",
                null, null
        );

        if (!(boolean) payResult.get("success")) {
            throw new RuntimeException((String) payResult.get("message"));
        }

        Payment payment = (Payment) payResult.get("payment");
        LocalDateTime expiry = LocalDateTime.now().plusDays(DURATION_DAYS);

        user.setPremium(true);
        user.setRole("premium");
        user.setPremiumBadge(true);
        user.setPremiumExpiresAt(expiry);
        userRepository.save(user);

        loyaltyService.awardPoints(user.getId(), "earned_subscription", 200, "Premium subscription bonus", null);

        return Map.of(
                "isPremium", true,
                "premiumExpiresAt", expiry,
                "premiumBadge", true,
                "payment", Map.of("transactionId", payment.getTransactionId(), "amount", YEARLY_PRICE),
                "benefits", List.of(
                        "20% off all rentals",
                        "Access to exclusive products",
                        "Priority customer support",
                        "Premium badge on profile",
                        "200 bonus loyalty points"
                )
        );
    }

    public Map<String, Object> getStatus(User user) {
        user.checkPremiumStatus();
        userRepository.save(user);
        long daysLeft = user.isPremium() && user.getPremiumExpiresAt() != null
                ? Math.max(0, ChronoUnit.DAYS.between(LocalDateTime.now(), user.getPremiumExpiresAt()))
                : 0;
        return Map.of(
                "isPremium", user.isPremium(),
                "premiumBadge", user.isPremiumBadge(),
                "daysRemaining", daysLeft,
                "plan", user.isPremium() ? "yearly" : "none",
                "price", YEARLY_PRICE
        );
    }

    public void cancel(User user) {
        if (!user.isPremium()) throw new RuntimeException("Not a premium subscriber.");
        user.setPremium(false);
        user.setPremiumExpiresAt(LocalDateTime.now());
        user.setRole("user");
        user.setPremiumBadge(false);
        userRepository.save(user);
    }
}
