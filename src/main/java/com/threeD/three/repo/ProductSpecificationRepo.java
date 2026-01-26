package com.threeD.three.repo;

import com.threeD.three.entity.ProductSpecifications;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ProductSpecificationRepo extends JpaRepository<ProductSpecifications, Long> {
    Optional<ProductSpecifications> findByProductId(Long id);
}
