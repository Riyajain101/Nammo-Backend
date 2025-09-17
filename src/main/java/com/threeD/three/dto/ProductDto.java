package com.threeD.three.dto;

import com.threeD.three.enums.CaliberType;
import com.threeD.three.enums.ProductStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ProductDto {
     private String productName;
        private String modelCode;
        private String description;
        private CaliberType caliber;
        private String status;
        private String mission;
        private String productStatus;
        private LocalDate createdAt;
        private LocalDate updatedAt;
   private boolean isHasVariant;
   private boolean isLeadFree;
    private boolean isHasProduct;



   private List<ProductSpecificationDto> specifications;
        private List<ProductImageDto> images;
        private List<ProductAnimationDto> animations;
   private String extraDetails;

}

