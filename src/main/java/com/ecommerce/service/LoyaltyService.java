package com.ecommerce.service;

import com.ecommerce.model.LoyaltyTransaction;
import com.ecommerce.model.User;
import com.ecommerce.repository.LoyaltyTransactionRepository;
import com.ecommerce.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class LoyaltyService {

    private final UserRepository userRepository;
    private final LoyaltyTransactionRepository loyaltyRepo;

    public Map<String, Object> awardPoints(String userId, String type, int points, String description, String referenceId) {
        User user = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("User not found"));
        user.setLoyaltyPoints(user.getLoyaltyPoints() + points);
        user.setTotalPointsEarned(user.getTotalPointsEarned() + points);
        user.updateLoyaltyTier();
        userRepository.save(user);

        LoyaltyTransaction txn = new LoyaltyTransaction();
        txn.setUserId(userId);
        txn.setType(type);
        txn.setPoints(points);
        txn.setDescription(description);
        txn.setReferenceId(referenceId);
        txn.setBalanceAfter(user.getLoyaltyPoints());
        loyaltyRepo.save(txn);

        return Map.of("newBalance", user.getLoyaltyPoints(), "tier", user.getLoyaltyTier());
    }

    public Map<String, Object> awardPurchasePoints(String userId, double amountSpent, String orderId) {
        int points = (int) amountSpent; // 1 point per $1
        return awardPoints(userId, "earned_purchase",
                points, String.format("Points for purchase of $%.2f", amountSpent), orderId);
    }

    public Map<String, Object> awardRentalPoints(String userId, double amountSpent, String rentalId) {
        int points = (int) (amountSpent * 2); // 2 points per $1
        return awardPoints(userId, "earned_rental",
                points, String.format("Points for rental worth $%.2f", amountSpent), rentalId);
    }

    public void awardReferralPoints(String referrerId, String referredId) {
        awardPoints(referrerId, "earned_referral", 100, "Referral bonus for inviting a friend", referredId);
        awardPoints(referredId, "earned_referral", 50, "Welcome bonus for joining via referral", referrerId);
    }

    public Map<String, Object> redeemPoints(String userId, int points, String description, String referenceId) {
        User user = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("User not found"));
        if (user.getLoyaltyPoints() < points) throw new RuntimeException("Insufficient loyalty points");
        user.setLoyaltyPoints(user.getLoyaltyPoints() - points);
        user.updateLoyaltyTier();
        userRepository.save(user);

        LoyaltyTransaction txn = new LoyaltyTransaction();
        txn.setUserId(userId);
        txn.setType("redeemed");
        txn.setPoints(-points);
        txn.setDescription(description);
        txn.setReferenceId(referenceId);
        txn.setBalanceAfter(user.getLoyaltyPoints());
        loyaltyRepo.save(txn);

        return Map.of("newBalance", user.getLoyaltyPoints(), "tier", user.getLoyaltyTier());
    }

    public Map<String, Object> getTierBenefits(String tier) {
        return switch (tier) {
            case "gold" -> Map.of("discount", "10%", "rentalDiscount", "10%", "freeShipping", true, "prioritySupport", false);
            case "platinum" -> Map.of("discount", "15%", "rentalDiscount", "15%", "freeShipping", true, "prioritySupport", true, "exclusiveAccess", true);
            default -> Map.of("discount", "5%", "rentalDiscount", "5%", "freeShipping", false, "prioritySupport", false);
        };
    }
}
