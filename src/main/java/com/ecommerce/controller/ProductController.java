package com.ecommerce.controller;

import com.ecommerce.dto.ApiResponse;
import com.ecommerce.dto.ProductDto;
import com.ecommerce.model.Product;
import com.ecommerce.model.User;
import com.ecommerce.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @GetMapping
    public ResponseEntity<ApiResponse<Map<String, Object>>> getAllProducts(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "12") int limit,
            @RequestParam(required = false) String category,
            @AuthenticationPrincipal User user) {

        boolean isPremium = user != null && (user.isPremium() || "admin".equals(user.getRole()));
        Page<Product> result = productService.getAllProducts(page, limit, category, isPremium);

        Map<String, Object> data = Map.of(
                "products", result.getContent(),
                "pagination", Map.of(
                        "total", result.getTotalElements(),
                        "page", page,
                        "pages", result.getTotalPages(),
                        "limit", limit
                )
        );
        return ResponseEntity.ok(ApiResponse.success(data));
    }

    @GetMapping("/inventory/alerts")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getInventoryAlerts() {
        List<Product> alerts = productService.getInventoryAlerts();
        return ResponseEntity.ok(ApiResponse.success(Map.of("alerts", alerts, "count", alerts.size())));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Product>> getProduct(
            @PathVariable String id,
            @AuthenticationPrincipal User user) {
        boolean isPremium = user != null && (user.isPremium() || "admin".equals(user.getRole()));
        Product product = productService.getProduct(id, isPremium);
        return ResponseEntity.ok(ApiResponse.success(product));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Product>> createProduct(
            @Valid @RequestBody ProductDto.CreateRequest req,
            @AuthenticationPrincipal User user) {
        Product product = productService.createProduct(req, user.getId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(product, "Product created."));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Product>> updateProduct(
            @PathVariable String id,
            @RequestBody ProductDto.UpdateRequest req) {
        Product product = productService.updateProduct(id, req);
        return ResponseEntity.ok(ApiResponse.success(product, "Product updated."));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteProduct(@PathVariable String id) {
        productService.deleteProduct(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Product deactivated."));
    }

    @PutMapping("/{id}/inventory")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> updateInventory(
            @PathVariable String id,
            @Valid @RequestBody ProductDto.InventoryUpdateRequest req) {
        Map<String, Object> result = productService.updateInventory(id, req);
        return ResponseEntity.ok(ApiResponse.success(result, "Inventory updated."));
    }
}
