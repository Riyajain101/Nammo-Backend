package com.threeD.three.dto;

import com.threeD.three.enums.CaliberType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ProductResponseDto {
    private String id;
    private String productName;
    private String modelCode;
    private CaliberType caliber;
    private boolean isActive;
   private String status;
   private String extraDetails;

}

