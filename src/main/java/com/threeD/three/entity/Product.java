package com.threeD.three.entity;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.threeD.three.enums.CaliberType;
import com.threeD.three.enums.ProductStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.List;
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Getter
@Setter

public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "product_seq")
    @SequenceGenerator(
            name = "product_seq",
            sequenceName = "product_seq",
            allocationSize = 1
    )
    private Long id;

    @Column(name="product_Name")
    private String productName;

    @Column(name="model_Code",unique = true)
    private String modelCode;

    @Column(name="description")
    private String description;

   private boolean isActive=true;

    private boolean isLeadFree=false;

    private boolean isHasVariant=false;

    private boolean isHasProduct=false;

   @Enumerated(EnumType.STRING)
   @Column(name="product_Status")
   private ProductStatus productStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "caliber")
    private CaliberType caliber;


    @Column(name="status",columnDefinition = "TEXT")
    private String status;

    @Column(name="mission",columnDefinition = "TEXT")
    private String mission;


    @Column(name="created_At")
    private LocalDate createdAt;

    @Column(name="updated_At")
    private LocalDate updatedAt;
    @JsonManagedReference

    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL)
    private List<ProductSpecifications> specifications;
    @JsonManagedReference
    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL)
    private List<ProductImages> images;


    @JsonManagedReference
    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL)
    private List<ProductAnimations> animations;

    @Column(name = "is_deleted")
    private boolean isDeleted = false;

    @Column(name = "extra_details", columnDefinition = "TEXT")
    private String extraDetails;


}


