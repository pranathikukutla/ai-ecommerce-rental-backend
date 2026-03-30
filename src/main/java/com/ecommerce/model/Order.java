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
@Document(collection = "orders")
public class Order {

    @Id
    private String id;

    private String userId;
    private String orderNumber;

    private List<OrderItem> items;

    private double subtotal;
    private double tax = 0;
    private double shippingFee = 0;
    private double discountAmount = 0;
    private double totalAmount;

    private ShippingAddress shippingAddress;

    // pending, confirmed, processing, shipped, delivered, cancelled, refunded
    private String status = "pending";

    private String paymentId;
    private int pointsAwarded = 0;
    private String notes = "";

    @CreatedDate
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;

    @Data
    @NoArgsConstructor
    public static class OrderItem {
        private String productId;
        private int quantity;
        private double priceAtPurchase;
        private double subtotal;
    }

    @Data
    @NoArgsConstructor
    public static class ShippingAddress {
        private String street;
        private String city;
        private String state;
        private String country;
        private String zip;
    }
}
