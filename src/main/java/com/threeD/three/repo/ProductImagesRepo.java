package com.threeD.three.repo;

import com.threeD.three.entity.ProductImages;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductImagesRepo extends JpaRepository<ProductImages,Long> {
    void deleteByProductId(Long id);
}
