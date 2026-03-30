package com.ecommerce.repository;

import com.ecommerce.model.LoyaltyTransaction;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface LoyaltyTransactionRepository extends MongoRepository<LoyaltyTransaction, String> {
    Page<LoyaltyTransaction> findByUserId(String userId, Pageable pageable);
    List<LoyaltyTransaction> findByUserIdOrderByCreatedAtDesc(String userId);
    Page<LoyaltyTransaction> findByUserIdAndType(String userId, String type, Pageable pageable);
}
