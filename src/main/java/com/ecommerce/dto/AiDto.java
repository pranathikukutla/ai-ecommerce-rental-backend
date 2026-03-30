package com.ecommerce.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

public class AiDto {

    @Data
    public static class ChatRequest {
        @NotBlank @Size(min = 1, max = 1000)
        private String message;
        private String sessionId;
    }

    @Data
    public static class StyleRequest {
        @NotBlank @Size(min = 5, max = 500)
        private String prompt;
        private String occasion;
        private String gender = "unisex";
    }

    @Data
    public static class SizeRequest {
        @NotNull @Min(100) @Max(250)
        private Double height; // cm

        @NotNull @Min(30) @Max(300)
        private Double weight; // kg

        private Double chest;
        private Double waist;
        private Double hips;

        @NotBlank
        private String gender; // male, female
    }

    @Data
    public static class SubscribeRequest {
        private String mockCardNumber = "4242424242424242";
    }
}
