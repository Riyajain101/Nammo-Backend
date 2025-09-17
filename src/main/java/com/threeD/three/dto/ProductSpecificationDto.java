package com.threeD.three.dto;


import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ProductSpecificationDto {
    private String label;
    @NotBlank(message = "label value should not be blank")
    private String value;
}
