package com.threeD.three.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;

import java.sql.Types;


@Entity
@Table(name = "Product_images")
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Getter
@Setter
@ToString(exclude = {"product"})
public class ProductImages {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "images_seq")
    @SequenceGenerator(
            name = "images_seq",
            sequenceName = "images_seq",
            allocationSize = 1
    )
    private Long id;
    @JsonBackReference

    @ManyToOne
    @JoinColumn(name = "product_Id")
    private Product product;

    @Lob
    @Column(name = "image_data", columnDefinition = "BYTEA")
    @JdbcTypeCode(Types.BINARY)
    private byte[] imageData;

    private String label;
    private String type;
}
