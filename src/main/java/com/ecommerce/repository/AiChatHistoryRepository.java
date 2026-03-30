package com.ecommerce.repository;

import com.ecommerce.model.AiChatHistory;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;
import java.util.Optional;

public interface AiChatHistoryRepository extends MongoRepository<AiChatHistory, String> {
    List<AiChatHistory> findByUserIdOrderByUpdatedAtDesc(String userId);
    List<AiChatHistory> findByUserIdAndFeatureType(String userId, String featureType);
    Optional<AiChatHistory> findByUserIdAndSessionIdAndFeatureType(String userId, String sessionId, String featureType);
    long countByFeatureType(String featureType);
}
