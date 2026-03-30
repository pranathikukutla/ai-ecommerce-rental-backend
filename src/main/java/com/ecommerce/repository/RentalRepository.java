package com.ecommerce.repository;

import com.ecommerce.model.Rental;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;

public interface RentalRepository extends MongoRepository<Rental, String> {
    Page<Rental> findByUserId(String userId, Pageable pageable);
    Page<Rental> findByUserIdAndStatus(String userId, String status, Pageable pageable);
    List<Rental> findByStatusAndExpectedReturnDateBefore(String status, LocalDateTime date);
    long countByStatus(String status);
}