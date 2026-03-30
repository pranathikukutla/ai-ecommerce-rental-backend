package com.ecommerce.dto;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

public class RentalDto {

    @Data
    public static class CreateRequest {
        @NotBlank(message = "Product ID is required")
        private String productId;

        @NotNull @Min(1)
        private Integer quantity;

        @NotNull(message = "Start date is required")
        private LocalDateTime startDate;

        @NotNull @Min(1) @Max(30)
        private Integer durationDays;
    }

    @Data
    public static class ReturnRequest {
        @NotBlank(message = "Condition is required")
        private String conditionOnReturn; // excellent, good, fair, damaged
        private String damageNotes;
    }
}
