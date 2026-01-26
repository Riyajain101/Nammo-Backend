package com.threeD.three.repo;


import com.threeD.three.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;


import java.util.List;
import java.util.Optional;

public interface ProductRepo extends JpaRepository<Product, Long> {
    boolean existsByModelCode(String modelCode);
    List<Product> findByIsDeletedFalseAndIsActiveTrue();

    Optional<Product> findByIdAndIsDeletedFalse(Long id);

    Optional<Product> findByIdAndIsDeletedFalseAndIsActiveTrue(Long id);
}
