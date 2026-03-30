package com.ecommerce.dto;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.util.List;

public class ProductDto {

    @Data
    public static class CreateRequest {
        @NotBlank(message = "Name is required")
        @Size(min = 2, max = 200)
        private String name;

        @NotBlank(message = "Description is required")
        @Size(min = 10)
        private String description;

        @NotBlank(message = "Category is required")
        private String category;

        private String subcategory;
        private String brand;

        @NotNull(message = "Price is required")
        @Min(value = 0, message = "Price must be >= 0")
        private Double price;

        private Double rentalPricePerDay;

        private List<String> images;
        private List<String> sizes;
        private List<String> colors;
        private List<String> tags;

        @NotNull(message = "Stock is required")
        @Min(value = 0)
        private Integer stock;

        private Boolean availableForRent = true;
        private Boolean availableForSale = true;
        private Boolean isExclusive = false;
        private String materialInfo;
    }

    @Data
    public static class UpdateRequest {
        private String name;
        private String description;
        private String category;
        private String subcategory;
        private String brand;
        private Double price;
        private Double rentalPricePerDay;
        private List<String> images;
        private List<String> sizes;
        private List<String> colors;
        private List<String> tags;
        private Integer stock;
        private Boolean availableForRent;
        private Boolean availableForSale;
        private Boolean isExclusive;
        private String materialInfo;
        private Boolean isActive;
    }

    @Data
    public static class InventoryUpdateRequest {
        @NotNull
        private Integer stock;
        @NotBlank
        private String operation; // set, add, subtract
    }
}
