package com.threeD.three.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.threeD.three.dto.*;
import com.threeD.three.entity.Product;
import com.threeD.three.entity.ProductAnimations;
import com.threeD.three.entity.ProductImages;
import com.threeD.three.entity.ProductSpecifications;
import com.threeD.three.enums.CaliberType;
import com.threeD.three.enums.ProductStatus;
import com.threeD.three.exception.ThreeDException;
import com.threeD.three.repo.ProductAnimationRepo;
import com.threeD.three.repo.ProductImagesRepo;
import com.threeD.three.repo.ProductRepo;
import com.threeD.three.repo.ProductSpecificationRepo;
import com.threeD.three.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepo productRepo;
    private final ProductAnimationRepo animationRepo;
    private final ProductSpecificationRepo specificationRepo;
    private final ProductImagesRepo imageRepo;

    @Transactional

    public void createProduct(ProductRequestDto dto) throws JsonProcessingException {
        if (dto == null) {
            throw new ThreeDException("Product data must not be null");
        }

        if (dto.getCreatedAt() != null && dto.getCreatedAt().isAfter(LocalDate.now())) {
            throw new ThreeDException("Created date cannot be in the future");
        }

        if (productRepo.existsByModelCode(dto.getModelCode())) {
            throw new ThreeDException("A product with the same model code already exists");
        }

        Product product = Product.builder()
                .productName(dto.getProductName())
                .modelCode(dto.getModelCode())
                .caliber(dto.getCaliber())
                .status(dto.getStatus())
                .mission(dto.getMission())
                .description(dto.getDescription())
                .createdAt(LocalDate.now())
                .updatedAt(LocalDate.now())

                .isActive(true)
                .productStatus(ProductStatus.PENDING)
                .isDeleted(false)
//                .isLeadFree(dto.getIsLeadFree() != null ? dto.getIsLeadFree() : false)
                .isLeadFree(dto.isLeadFree())
                .isHasProduct(dto.isHasVariant())
                .isHasVariant(dto.isHasVariant())
//                .isHasVariant(dto.getIsHasVariant() != null ? dto.getIsHasVariant() : false)
//                .isHasProduct(dto.getIsHasProduct() != null ? dto.getIsHasProduct() : false)

                .build();

        if (dto.getSpecifications() != null) {
            List<ProductSpecifications> specifications = dto.getSpecifications().stream()
                    .map(specDto -> ProductSpecifications.builder()
                            .label(specDto.getLabel())
                            .value(specDto.getValue())
                            .product(product)
                            .build())
                    .collect(Collectors.toList());
            product.setSpecifications(specifications);
        }

        if (dto.getImages() != null) {
            List<ProductImages> images = dto.getImages().stream()
                    .map(imgDto -> ProductImages.builder()
                            .imageData(Base64.getDecoder().decode(imgDto.getImageData()))
                            .label(imgDto.getLabel())
                            .type(imgDto.getType())
                            .product(product)
                            .build())
                    .collect(Collectors.toList());
            product.setImages(images);
        }

        if (dto.getAnimations() != null) {
            List<ProductAnimations> animations = dto.getAnimations().stream()
                    .map(animDto -> {
                        if (animDto.getUploadedAt().isAfter(LocalDate.now())) {
                            throw new ThreeDException("Uploaded date must not be in the future for animation");
                        }
                        return ProductAnimations.builder()
                                .animationUrl(animDto.getAnimationUrl())
                                .animationType(animDto.getAnimationType())
                                .uploadedAt(animDto.getUploadedAt())
                                .product(product)
                                .build();
                    }).collect(Collectors.toList());
            product.setAnimations(animations);
        }

        if (dto.getExtraDetails() != null) {
            ObjectMapper mapper = new ObjectMapper();
            String extraDetailsJson = mapper.writeValueAsString(dto.getExtraDetails());
            product.setExtraDetails(extraDetailsJson);
        }

        productRepo.save(product);
    }



    @Override
    public ProductDto getProductById(Long id) {
        Product product = productRepo.findByIdAndIsDeletedFalseAndIsActiveTrue(id)
                .orElseThrow(() -> new ThreeDException("Product not found or is deleted"));

        return convertToResponse(product);
    }

    @Override
    @Transactional
    public void approveProduct(Long id) {
        Product product = productRepo.findByIdAndIsDeletedFalseAndIsActiveTrue(id)
                .orElseThrow(() -> new ThreeDException("Product not found"));

        if (product.getProductStatus() == ProductStatus.APPROVED) {
            throw new ThreeDException("Product is already approved");
        }

        product.setProductStatus(ProductStatus.APPROVED);
        product.setUpdatedAt(LocalDate.now());
        productRepo.save(product);
    }

    @Transactional
    @Override
    public void rejectProduct(Long productId) {
        Product product = productRepo.findByIdAndIsDeletedFalse(productId)
                .orElseThrow(() -> new ThreeDException("Product not found"));

        if (product.getProductStatus() == ProductStatus.REJECTED) {
            throw new ThreeDException("Product is already rejected");
        }

        product.setProductStatus(ProductStatus.REJECTED);
        product.setUpdatedAt(LocalDate.now());
        productRepo.save(product);
    }

    @Override
    public void CreateProduct(String productDataJson, String specificationsJson,
                                        String imagesMetaDataJson, List<MultipartFile> imageFiles) {

        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        if (imageFiles != null) {
            for (MultipartFile file : imageFiles) {
                System.out.println("Received File: " + file.getOriginalFilename() + " | Size: " + file.getSize());
            }
        }

        try {
            ProductRequestDto productRequestDto = mapper.readValue(productDataJson, ProductRequestDto.class);
            List<ProductSpecificationDto> specificationDtoList = mapper.readValue(specificationsJson, new TypeReference<List<ProductSpecificationDto>>() {});
            List<ProductImageDto> imageMetaDataList = mapper.readValue(imagesMetaDataJson, new TypeReference<List<ProductImageDto>>() {});

            List<ProductImageDto> combinedImageDtoList = combineImageMetaDataAndFiles(imageMetaDataList, imageFiles);
            productRequestDto.setSpecifications(specificationDtoList);
            productRequestDto.setImages(combinedImageDtoList);

            createProduct(productRequestDto);

        } catch (IOException e) {
            throw new ThreeDException("Failed to process input data: " + e.getMessage());
        }
    }
    private List<ProductImageDto> combineImageMetaDataAndFiles(List<ProductImageDto> imageMetaDataList, List<MultipartFile> imageFiles) {
        if (imageMetaDataList.size() != imageFiles.size()) {
            throw new ThreeDException("Mismatch between image metadata and file count");
        }

        for (int i = 0; i < imageFiles.size(); i++) {
            MultipartFile file = imageFiles.get(i);
            try {
                String base64Image = Base64.getEncoder().encodeToString(file.getBytes());
                imageMetaDataList.get(i).setImageData(base64Image);
            } catch (IOException e) {
                throw new ThreeDException("Failed to process image file: " + file.getOriginalFilename());
            }
        }

        return imageMetaDataList;
    }

    @Override
    public void deleteProduct(Long id) {
        Product product = (Product) productRepo.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new ThreeDException("Product not found or already deleted"));
        product.setDeleted(true);
        productRepo.save(product);
    }
    @Override
    public List<ProductResponseDto> getAllProducts() {
        return productRepo.findByIsDeletedFalseAndIsActiveTrue().stream()
                .map(product -> ProductResponseDto.builder()
                        .id(product.getId().toString())
                        .productName(product.getProductName())
                        .modelCode(product.getModelCode())
                        .caliber(product.
                                getCaliber())
                        .isActive(product.isActive())
                        .status(product.getStatus())
                        .build())
                .collect(Collectors.toList());
    }
    public ProductDto convertToResponse(Product product) {
        Map<String, Object> extraDetailsMap = null;

        try {
            ObjectMapper objectMapper = new ObjectMapper();

            if (product.getExtraDetails() != null) {
                extraDetailsMap = objectMapper.readValue(
                        product.getExtraDetails(),
                        new TypeReference<Map<String, Object>>() {}
                );
            }
        } catch (JsonProcessingException e) {
            throw new ThreeDException("Error ");
        }
        return ProductDto.builder()
                .productName(product.getProductName())
                .modelCode(product.getModelCode())
                .description(product.getDescription())
                .caliber(CaliberType.valueOf(product.getCaliber().toString()))
                .status(product.getStatus())
                .mission(product.getMission())
                .createdAt(product.getCreatedAt())
                .updatedAt(product.getUpdatedAt())
                .extraDetails(product.getExtraDetails())
                .productStatus(String.valueOf(product.getProductStatus()))
                .isHasVariant(product.isHasVariant())
                .isHasProduct(product.isHasProduct())

                .isLeadFree(product.isLeadFree())
                .specifications(product.getSpecifications().stream().map(spec ->
                        new ProductSpecificationDto(spec.getLabel(), spec.getValue())
                ).toList())

                .images(product.getImages().stream().map(img -> {
                    byte[] imageBytes = img.getImageData();
                    String encodedImage = imageBytes != null ? Base64.getEncoder().encodeToString(imageBytes) : null;
                    return new ProductImageDto(encodedImage, img.getLabel(), img.getType());
                }).toList())

                .animations(product.getAnimations().stream().map(anim ->
                        new ProductAnimationDto(anim.getAnimationUrl(), anim.getAnimationType(), anim.getUploadedAt())
                ).toList())

                .build();

    }

}

