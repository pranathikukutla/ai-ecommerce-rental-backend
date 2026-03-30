package com.ecommerce.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@Document(collection = "products")
public class Product {

    @Id
    private String id;

    private String name;
    private String description;
    private String category; // clothing, shoes, accessories, bags, jewelry, electronics, other
    private String subcategory = "";
    private String brand = "";

    private double price;
    private double rentalPricePerDay = 0;

    private List<String> images;
    private List<String> sizes;
    private List<String> colors;
    private List<String> tags;

    // Inventory
    private int stock = 0;
    private int rentedQuantity = 0;
    private boolean availableForRent = true;
    private boolean availableForSale = true;
    private boolean isExclusive = false;

    // Sustainability
    private int sustainabilityScore = 0;
    private String materialInfo = "";

    // Stats
    private int totalSold = 0;
    private int totalRented = 0;
    private double averageRating = 0;
    private int reviewCount = 0;

    private String addedBy;
    private boolean isActive = true;

    @CreatedDate
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;

    public int getAvailableStock() {
        return Math.max(0, stock - rentedQuantity);
    }

    public void calculateRentalPrice() {
        if (this.rentalPricePerDay == 0) {
            this.rentalPricePerDay = Math.round(this.price * 0.15 * 100.0) / 100.0;
        }
    }
}
