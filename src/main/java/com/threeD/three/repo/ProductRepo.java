package com.threeD.three.repo;


import com.threeD.three.entity.Product;
import jakarta.validation.constraints.NotBlank;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;


import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProductRepo extends JpaRepository<Product, Long> {
    boolean existsByModelCode(String modelCode);
    List<Product> findByIsDeletedFalseAndIsActiveTrue();

    Optional<Product> findByIdAndIsDeletedFalse(Long id);

    Optional<Product> findByIdAndIsDeletedFalseAndIsActiveTrue(Long id);
}
