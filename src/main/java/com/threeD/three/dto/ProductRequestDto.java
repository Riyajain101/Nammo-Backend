package com.threeD.three.dto;


import com.threeD.three.enums.CaliberType;
import com.threeD.three.enums.ProductStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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
public class ProductRequestDto {

    @NotBlank(message = "Product name cannot be blank")
    private String productName;

    @NotBlank(message = "Model code cannot be blank")
    private String modelCode;

    @NotNull(message = "Caliber cannot be blank")
    private CaliberType caliber;

    @NotBlank(message = "Status cannot be blank")
    private String status;

    @NotBlank(message = "Mission cannot be blank")
    private String mission;

    private String description;

    private LocalDate createdAt;
    private LocalDate updatedAt;

    private List<ProductSpecificationDto> specifications;

    private List<ProductImageDto> images;
    private List<ProductAnimationDto> animations;
    private boolean isLeadFree;
    private boolean isHasVariant;
    private boolean isHasProduct;

    private Map<String, Object> extraDetails;

}
