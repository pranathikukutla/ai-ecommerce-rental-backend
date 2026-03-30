package com.ecommerce.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@Document(collection = "aichathistories")
public class AiChatHistory {

    @Id
    private String id;

    private String userId;
    private String sessionId;
    private String featureType; // chatbot, style_recommendation, size_predictor

    private List<Message> messages = new ArrayList<>();
    private int totalTokensUsed = 0;
    private boolean isActive = true;

    @CreatedDate
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;

    @Data
    @NoArgsConstructor
    public static class Message {
        private String role; // user, assistant
        private String content;
        private LocalDateTime timestamp = LocalDateTime.now();
    }
}
