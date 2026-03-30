package com.ecommerce.service;

import com.ecommerce.dto.RentalDto;
import com.ecommerce.model.Payment;
import com.ecommerce.model.Product;
import com.ecommerce.model.Rental;
import com.ecommerce.model.User;
import com.ecommerce.repository.ProductRepository;
import com.ecommerce.repository.RentalRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class RentalService {

    private final RentalRepository rentalRepository;
    private final ProductRepository productRepository;
    private final PaymentService paymentService;
    private final LoyaltyService loyaltyService;

    public Map<String, Object> createRental(RentalDto.CreateRequest req, User user) {
        Product product = productRepository.findById(req.getProductId())
                .orElseThrow(() -> new RuntimeException("Product not found."));

        if (!product.isActive()) throw new RuntimeException("Product not found.");
        if (!product.isAvailableForRent()) throw new RuntimeException("Product not available for rent.");
        if (product.isExclusive() && !user.isPremium()) throw new RuntimeException("Exclusive product — Premium required.");
        if (product.getAvailableStock() < req.getQuantity())
            throw new RuntimeException("Only " + product.getAvailableStock() + " unit(s) available.");

        // Calculate fees
        double dailyRate = product.getRentalPricePerDay();
        double baseFee = Math.round(dailyRate * req.getDurationDays() * 100.0) / 100.0;
        double discountRate = calculateDiscount(user);
        double discountAmount = Math.round(baseFee * discountRate * 100.0) / 100.0;
        double totalFee = Math.round((baseFee - discountAmount) * 100.0) / 100.0;

        LocalDateTime start = req.getStartDate();
        LocalDateTime expectedReturn = start.plusDays(req.getDurationDays());

        // Process payment
        Map<String, Object> payResult = paymentService.processPayment(
                user.getId(), "rental", totalFee,
                "Rental: " + product.getName() + " x" + req.getQuantity() + " for " + req.getDurationDays() + " days",
                null, null, null
        );

        if (!(boolean) payResult.get("success")) {
            throw new RuntimeException((String) payResult.get("message"));
        }

        Payment payment = (Payment) payResult.get("payment");

        // Create rental
        Rental rental = new Rental();
        rental.setUserId(user.getId());
        rental.setProductId(req.getProductId());
        rental.setQuantity(req.getQuantity());
        rental.setStartDate(start);
        rental.setExpectedReturnDate(expectedReturn);
        rental.setDurationDays(req.getDurationDays());
        rental.setDailyRate(dailyRate);
        rental.setBaseFee(baseFee);
        rental.setDiscountApplied(discountRate);
        rental.setDiscountAmount(discountAmount);
        rental.setTotalRentalFee(totalFee);
        rental.setFinalAmount(totalFee);
        rental.setStatus("active");
        rental.setPaymentId(payment.getId());
        Rental saved = rentalRepository.save(rental);

        // Update product stock
        product.setRentedQuantity(product.getRentedQuantity() + req.getQuantity());
        product.setTotalRented(product.getTotalRented() + req.getQuantity());
        productRepository.save(product);

        // Award loyalty points
        loyaltyService.awardRentalPoints(user.getId(), totalFee, saved.getId());

        return Map.of("rental", saved, "payment", Map.of(
                "transactionId", payment.getTransactionId(),
                "amount", payment.getAmount(),
                "status", payment.getStatus()
        ));
    }

    public Page<Rental> getMyRentals(String userId, String status, int page, int limit) {
        PageRequest pageable = PageRequest.of(page - 1, limit, Sort.by("createdAt").descending());
        if (status != null && !status.isBlank()) {
            return rentalRepository.findByUserIdAndStatus(userId, status, pageable);
        }
        return rentalRepository.findByUserId(userId, pageable);
    }

    public Rental getRental(String id, String userId, boolean isAdmin) {
        Rental rental = rentalRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Rental not found."));
        if (!isAdmin && !rental.getUserId().equals(userId)) {
            throw new RuntimeException("Access denied.");
        }
        return rental;
    }

    public Map<String, Object> returnRental(String id, RentalDto.ReturnRequest req, String userId) {
        Rental rental = rentalRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Rental not found."));
        if (!rental.getUserId().equals(userId)) throw new RuntimeException("Access denied.");
        if (!"active".equals(rental.getStatus()) && !"overdue".equals(rental.getStatus()))
            throw new RuntimeException("Rental is not active.");

        Product product = productRepository.findById(rental.getProductId())
                .orElseThrow(() -> new RuntimeException("Product not found."));

        LocalDateTime now = LocalDateTime.now();
        long daysOverdue = Math.max(0, ChronoUnit.DAYS.between(rental.getExpectedReturnDate(), now));
        double lateFee = daysOverdue > 0 ? Math.round(product.getPrice() * 0.05 * daysOverdue * 100.0) / 100.0 : 0;

        rental.setActualReturnDate(now);
        rental.setConditionOnReturn(req.getConditionOnReturn());
        rental.setDamageNotes(req.getDamageNotes() != null ? req.getDamageNotes() : "");
        rental.setLateFee(lateFee);
        rental.setFinalAmount(rental.getTotalRentalFee() + lateFee);
        rental.setStatus("returned");
        rentalRepository.save(rental);

        product.setRentedQuantity(Math.max(0, product.getRentedQuantity() - rental.getQuantity()));
        productRepository.save(product);

        return Map.of("rental", rental, "daysOverdue", daysOverdue, "lateFee", lateFee);
    }

    public Map<String, Object> getRentalRecommendation(String category, String occasion) {
        return switch (category) {
            case "clothing" -> "wedding".equals(occasion)
                    ? Map.of("duration", 3, "reason", "3 days covers event + fitting + return.")
                    : Map.of("duration", 5, "reason", "5 days gives flexibility to wear multiple times.");
            case "shoes" -> Map.of("duration", 3, "reason", "3 days is the sweet spot for shoe rentals.");
            case "bags" -> Map.of("duration", 7, "reason", "7 days lets you use the bag across multiple outfits.");
            case "jewelry" -> "wedding".equals(occasion)
                    ? Map.of("duration", 2, "reason", "2 days covers the ceremony and photoshoot.")
                    : Map.of("duration", 3, "reason", "3 days for wearing and easy return.");
            default -> Map.of("duration", 5, "reason", "5 days is our most popular rental duration.");
        };
    }

    public List<Rental> getOverdueRentals() {
        List<Rental> overdue = rentalRepository.findByStatusAndExpectedReturnDateBefore("active", LocalDateTime.now());
        overdue.forEach(r -> {
            r.setStatus("overdue");
            rentalRepository.save(r);
        });
        return overdue;
    }

    private double calculateDiscount(User user) {
        if (user.isPremium()) return 0.20;
        return switch (user.getLoyaltyTier()) {
            case "platinum" -> 0.15;
            case "gold" -> 0.10;
            default -> 0.0;
        };
    }
}
