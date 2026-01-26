package com.threeD.three.controller;


import com.threeD.three.dto.ApiResponse;
import com.threeD.three.dto.ProductDto;
import com.threeD.three.dto.ProductResponseDto;
import com.threeD.three.service.ProductService;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse> createProduct(
            @RequestPart("productData") String productDataJson,
            @RequestPart("specifications") String specificationsJson,
            @RequestPart("imagesMetaData") String imagesMetaDataJson,
            @RequestPart("imageFiles") List<MultipartFile> imageFiles) {

        productService.CreateProduct(productDataJson, specificationsJson, imagesMetaDataJson, imageFiles);

        ApiResponse response = ApiResponse.builder()
                .code(HttpStatus.OK.value())
                .message("Product created successfully")
                .data(null)
                .build();

        return ResponseEntity.ok(response);
    }


    @GetMapping
    public ResponseEntity<ApiResponse> getAllProducts() {
        List<ProductResponseDto> data = productService.getAllProducts();

        return ResponseEntity.ok(
                ApiResponse.builder()
                        .code(200)
                        .message("All Products Fetched")
                        .data(data)
                        .build()
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse> getProductById(@PathVariable Long id) {
        ProductDto product = productService.getProductById(id);
        return ResponseEntity.ok(
                ApiResponse.builder()
                        .code(200)
                        .message(" product fetched sucessfully")
                        .data(product)
                        .build()
        );
    }


    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return ResponseEntity.ok(
                ApiResponse.builder()
                        .code(200)
                        .message(" Product Deleted sucessfully")
                        .data(null)
                        .build()
        );
    }
    @PutMapping("/{id}/approve")
    public ResponseEntity<ApiResponse> approveProduct(@PathVariable Long id) {
        productService.approveProduct(id);
        return ResponseEntity.ok(
                 ApiResponse.builder()
                         .code(200)
                         .message("Product Approved Successfully")
                         .data(null)
                         .build());
    }

    @PutMapping("/{id}/reject")
    public ResponseEntity<ApiResponse> rejectProduct(@PathVariable Long id) {
        productService.rejectProduct(id);
        return ResponseEntity.ok(
                ApiResponse.builder()
                        .code(200)
                        .message("Product Rejected Successfully")
                        .data(null)
                        .build());
    }

}