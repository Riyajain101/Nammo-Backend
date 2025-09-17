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
public class ProductImageDto {
    private String imageData;

    @NotBlank(message = "Label is required")
    private String label;

    @NotBlank(message = "Type is required")
    private String type;
}
