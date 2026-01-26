package com.threeD.three.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data


public class ProductAnimations {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "animation_seq")
    @SequenceGenerator(
            name = "animation_seq",
            sequenceName = "animation_seq",
            allocationSize = 1
    )
    private Long id;

    @ManyToOne
    @JsonBackReference

    @JoinColumn(name = "product_Id")
    private Product product;

@Column(name="animation_Url")
    private String animationUrl;

@Column(name="animation_Type")
    private String animationType;

@Column(name="updated_At")
    private LocalDate uploadedAt;
}
