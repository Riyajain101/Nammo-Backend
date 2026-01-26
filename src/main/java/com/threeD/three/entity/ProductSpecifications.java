package com.threeD.three.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class ProductSpecifications {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "spf_seq")
    @SequenceGenerator(
            name = "specification_seq",
            sequenceName = "specification_seq",
            allocationSize = 1
    )
    private Long id;

    @ManyToOne
    @JsonBackReference

    @JoinColumn(name = "product_id")
    private Product product;

    private String label;
    private String value;
}
