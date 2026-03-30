package com.ecommerce.dto;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.util.List;

public class PaymentDto {

    @Data
    public static class PurchaseRequest {
        @NotNull @Size(min = 1)
        private List<PurchaseItem> items;

        @NotNull
        private ShippingAddress shippingAddress;

        private String mockCardNumber = "4242424242424242";

        @Data
        public static class PurchaseItem {
            @NotBlank
            private String productId;
            @NotNull @Min(1)
            private Integer quantity;
        }

        @Data
        public static class ShippingAddress {
            @NotBlank private String street;
            @NotBlank private String city;
            @NotBlank private String state;
            @NotBlank private String country;
            @NotBlank private String zip;
        }
    }

    @Data
    public static class RefundRequest {
        private Double refundAmount;
    }
}
