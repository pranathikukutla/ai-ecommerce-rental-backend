package com.ecommerce.service;

import com.ecommerce.dto.ProductDto;
import com.ecommerce.model.Product;
import com.ecommerce.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    public Page<Product> getAllProducts(int page, int limit, String category, boolean isPremium) {
        Pageable pageable = PageRequest.of(page - 1, limit, Sort.by("createdAt").descending());
        if (category != null && !category.isBlank()) {
            return productRepository.findByIsActiveTrueAndCategory(category, pageable);
        }
        if (!isPremium) {
            return productRepository.findByIsActiveTrueAndIsExclusiveFalse(pageable);
        }
        return productRepository.findByIsActiveTrue(pageable);
    }

    public Product getProduct(String id, boolean isPremium) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found."));
        if (!product.isActive()) throw new RuntimeException("Product not found.");
        if (product.isExclusive() && !isPremium) {
            throw new RuntimeException("This is an exclusive product for Premium members only.");
        }
        return product;
    }

    public Product createProduct(ProductDto.CreateRequest req, String adminId) {
        Product p = new Product();
        p.setName(req.getName());
        p.setDescription(req.getDescription());
        p.setCategory(req.getCategory());
        p.setSubcategory(req.getSubcategory() != null ? req.getSubcategory() : "");
        p.setBrand(req.getBrand() != null ? req.getBrand() : "");
        p.setPrice(req.getPrice());
        p.setStock(req.getStock());
        p.setImages(req.getImages());
        p.setSizes(req.getSizes());
        p.setColors(req.getColors());
        p.setTags(req.getTags());
        if (req.getAvailableForRent() != null) p.setAvailableForRent(req.getAvailableForRent());
        if (req.getAvailableForSale() != null) p.setAvailableForSale(req.getAvailableForSale());
        if (req.getIsExclusive() != null) p.setExclusive(req.getIsExclusive());
        if (req.getMaterialInfo() != null) p.setMaterialInfo(req.getMaterialInfo());
        if (req.getRentalPricePerDay() != null) p.setRentalPricePerDay(req.getRentalPricePerDay());
        p.setAddedBy(adminId);
        p.calculateRentalPrice();
        return productRepository.save(p);
    }

    public Product updateProduct(String id, ProductDto.UpdateRequest req) {
        Product p = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found."));
        if (req.getName() != null) p.setName(req.getName());
        if (req.getDescription() != null) p.setDescription(req.getDescription());
        if (req.getCategory() != null) p.setCategory(req.getCategory());
        if (req.getPrice() != null) p.setPrice(req.getPrice());
        if (req.getStock() != null) p.setStock(req.getStock());
        if (req.getAvailableForRent() != null) p.setAvailableForRent(req.getAvailableForRent());
        if (req.getAvailableForSale() != null) p.setAvailableForSale(req.getAvailableForSale());
        if (req.getIsExclusive() != null) p.setExclusive(req.getIsExclusive());
        if (req.getIsActive() != null) p.setActive(req.getIsActive());
        if (req.getRentalPricePerDay() != null) p.setRentalPricePerDay(req.getRentalPricePerDay());
        return productRepository.save(p);
    }

    public void deleteProduct(String id) {
        Product p = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found."));
        p.setActive(false);
        productRepository.save(p);
    }

    public Map<String, Object> updateInventory(String id, ProductDto.InventoryUpdateRequest req) {
        Product p = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found."));
        switch (req.getOperation()) {
            case "add" -> p.setStock(p.getStock() + req.getStock());
            case "subtract" -> p.setStock(Math.max(0, p.getStock() - req.getStock()));
            default -> p.setStock(req.getStock());
        }
        productRepository.save(p);
        return Map.of("stock", p.getStock(), "lowStockAlert", p.getStock() <= 5);
    }

    public List<Product> getInventoryAlerts() {
        return productRepository.findByIsActiveTrueAndStockLessThanEqual(5);
    }
}
