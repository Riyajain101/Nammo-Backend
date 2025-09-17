package com.threeD.three.service;

import com.threeD.three.dto.ProductDto;
import com.threeD.three.dto.ProductRequestDto;
import com.threeD.three.dto.ProductResponseDto;
import jakarta.validation.Valid;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface ProductService {
//   void createProduct( ProductRequestDto productRequestDto);

    List<ProductResponseDto> getAllProducts();
    void deleteProduct(Long id);

    ProductDto getProductById(Long id);


    void approveProduct(Long id);

    void rejectProduct(Long id);


 void CreateProduct(String productDataJson, String specificationsJson, String imagesMetaDataJson, List<MultipartFile> imageFiles);

}
