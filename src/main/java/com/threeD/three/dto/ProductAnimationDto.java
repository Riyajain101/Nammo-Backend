package com.threeD.three.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ProductAnimationDto {
    @NotBlank(message = "Animation URL is required")
    private String animationUrl;

    @NotBlank(message = "Animation type is required")

    private String animationType;

    @NotNull(message = "Uploaded date is required")
    @PastOrPresent(message = "Uploaded date must be today or in the past")
    private LocalDate uploadedAt;

}
