package com.ecommerce.controller;

import com.ecommerce.dto.ApiResponse;
import com.ecommerce.model.LoyaltyTransaction;
import com.ecommerce.model.User;
import com.ecommerce.repository.LoyaltyTransactionRepository;
import com.ecommerce.repository.UserRepository;
import com.ecommerce.service.LoyaltyService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/loyalty")
@RequiredArgsConstructor
public class LoyaltyController {

    private final LoyaltyService loyaltyService;
    private final LoyaltyTransactionRepository loyaltyRepo;
    private final UserRepository userRepository;

    @GetMapping("/tiers")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getAllTiers() {
        Map<String, Object> tiers = Map.of("tiers", List.of(
                Map.of("name", "silver", "minPoints", 0, "maxPoints", 499,
                        "benefits", loyaltyService.getTierBenefits("silver")),
                Map.of("name", "gold", "minPoints", 500, "maxPoints", 1999,
                        "benefits", loyaltyService.getTierBenefits("gold")),
                Map.of("name", "platinum", "minPoints", 2000, "maxPoints", "unlimited",
                        "benefits", loyaltyService.getTierBenefits("platinum"))
        ));
        return ResponseEntity.ok(ApiResponse.success(tiers));
    }

    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getDashboard(
            @AuthenticationPrincipal User user) {

        List<LoyaltyTransaction> recent = loyaltyRepo.findByUserIdOrderByCreatedAtDesc(user.getId())
                .stream().limit(10).toList();

        String nextTier = switch (user.getLoyaltyTier()) {
            case "silver" -> "gold";
            case "gold" -> "platinum";
            default -> "max tier reached";
        };
        int pointsToNext = switch (user.getLoyaltyTier()) {
            case "silver" -> Math.max(0, 500 - user.getLoyaltyPoints());
            case "gold" -> Math.max(0, 2000 - user.getLoyaltyPoints());
            default -> 0;
        };

        Map<String, Object> data = Map.of(
                "points", user.getLoyaltyPoints(),
                "totalEarned", user.getTotalPointsEarned(),
                "tier", user.getLoyaltyTier(),
                "benefits", loyaltyService.getTierBenefits(user.getLoyaltyTier()),
                "nextTier", nextTier,
                "pointsToNextTier", pointsToNext,
                "referralCode", user.getReferralCode(),
                "referralCount", user.getReferralCount(),
                "recentTransactions", recent
        );
        return ResponseEntity.ok(ApiResponse.success(data));
    }

    @GetMapping("/transactions")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getTransactions(
            @AuthenticationPrincipal User user,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int limit) {

        Page<LoyaltyTransaction> result = loyaltyRepo.findByUserId(
                user.getId(), PageRequest.of(page - 1, limit, Sort.by("createdAt").descending()));

        return ResponseEntity.ok(ApiResponse.success(Map.of(
                "transactions", result.getContent(),
                "pagination", Map.of("total", result.getTotalElements(), "page", page, "pages", result.getTotalPages())
        )));
    }

    @GetMapping("/leaderboard")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getLeaderboard() {
        List<User> top = userRepository.findAll(
                PageRequest.of(0, 10, Sort.by("loyaltyPoints").descending())).getContent();
        return ResponseEntity.ok(ApiResponse.success(Map.of("leaderboard", top)));
    }
}
