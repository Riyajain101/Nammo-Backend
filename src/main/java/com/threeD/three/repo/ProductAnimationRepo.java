package com.threeD.three.repo;

import com.threeD.three.entity.ProductAnimations;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductAnimationRepo extends JpaRepository<ProductAnimations,Long> {
    void deleteByProductId(Long id);
}
