package com.ecommerce.controller;

import com.ecommerce.dto.ApiResponse;
import com.ecommerce.model.User;
import com.ecommerce.model.Wishlist;
import com.ecommerce.repository.WishlistRepository;
import com.ecommerce.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/wishlist")
@RequiredArgsConstructor
public class WishlistController {

    private final WishlistRepository wishlistRepository;
    private final ProductRepository productRepository;

    @GetMapping
    public ResponseEntity<ApiResponse<Wishlist>> getWishlist(@AuthenticationPrincipal User user) {
        Wishlist wishlist = wishlistRepository.findByUserId(user.getId())
                .orElseGet(() -> { Wishlist w = new Wishlist(); w.setUserId(user.getId()); return w; });
        return ResponseEntity.ok(ApiResponse.success(wishlist));
    }

    @PostMapping("/{productId}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> addToWishlist(
            @AuthenticationPrincipal User user,
            @PathVariable String productId) {

        if (!productRepository.existsById(productId)) {
            throw new RuntimeException("Product not found.");
        }

        Wishlist wishlist = wishlistRepository.findByUserId(user.getId())
                .orElseGet(() -> { Wishlist w = new Wishlist(); w.setUserId(user.getId()); return w; });

        boolean exists = wishlist.getItems().stream()
                .anyMatch(i -> i.getProductId().equals(productId));
        if (exists) throw new RuntimeException("Already in wishlist.");

        Wishlist.WishlistItem item = new Wishlist.WishlistItem();
        item.setProductId(productId);
        wishlist.getItems().add(item);
        wishlistRepository.save(wishlist);

        return ResponseEntity.ok(ApiResponse.success(
                Map.of("itemCount", wishlist.getItems().size()), "Added to wishlist."));
    }

    @DeleteMapping("/{productId}")
    public ResponseEntity<ApiResponse<Void>> removeFromWishlist(
            @AuthenticationPrincipal User user,
            @PathVariable String productId) {

        wishlistRepository.findByUserId(user.getId()).ifPresent(wishlist -> {
            wishlist.getItems().removeIf(i -> i.getProductId().equals(productId));
            wishlistRepository.save(wishlist);
        });
        return ResponseEntity.ok(ApiResponse.success(null, "Removed from wishlist."));
    }

    @DeleteMapping("/clear")
    public ResponseEntity<ApiResponse<Void>> clearWishlist(@AuthenticationPrincipal User user) {
        wishlistRepository.findByUserId(user.getId()).ifPresent(wishlist -> {
            wishlist.getItems().clear();
            wishlistRepository.save(wishlist);
        });
        return ResponseEntity.ok(ApiResponse.success(null, "Wishlist cleared."));
    }
}
