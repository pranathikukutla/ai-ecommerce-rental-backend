package com.ecommerce.repository;

import com.ecommerce.model.Payment;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface PaymentRepository extends MongoRepository<Payment, String> {
    Page<Payment> findByUserId(String userId, Pageable pageable);
    Page<Payment> findByUserIdAndType(String userId, String type, Pageable pageable);
    Optional<Payment> findByTransactionId(String transactionId);
    long countByStatus(String status);
}
