package com.ecommerce.repository;

import com.ecommerce.model.Product;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface ProductRepository extends MongoRepository<Product, String> {
    Page<Product> findByIsActiveTrue(Pageable pageable);
    Page<Product> findByIsActiveTrueAndCategory(String category, Pageable pageable);
    Page<Product> findByIsActiveTrueAndIsExclusiveFalse(Pageable pageable);
    List<Product> findByIsActiveTrueAndStockLessThanEqual(int threshold);
    List<Product> findByIsActiveTrueAndStockEquals(int stock);
    long countByIsActiveTrue();
}
