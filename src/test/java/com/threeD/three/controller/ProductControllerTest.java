package com.threeD.three.controller;

import com.threeD.three.controller.ProductController;
import com.threeD.three.dto.ApiResponse;
import com.threeD.three.dto.ProductDto;
import com.threeD.three.dto.ProductResponseDto;
import com.threeD.three.exception.ThreeDException;
import com.threeD.three.service.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProductControllerTest {

    @Mock
    private ProductService productService;

    @InjectMocks
    private ProductController productController;

    private ProductResponseDto product1;
    private ProductResponseDto product2;
    private ProductDto productDto;


    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        product1 = ProductResponseDto.builder()
                .id("1")
                .productName("Bullet X")
                .modelCode("BX100")
                .status("ACTIVE")
                .isActive(true)
                .build();

        product2 = ProductResponseDto.builder()
                .id("2")
                .productName("Bullet Y")
                .modelCode("BY200")
                .status("ACTIVE")
                .isActive(true)
                .build();

        productDto = ProductDto.builder()
                .productName("Bullet X")
                .modelCode("BX100")
                .status("ACTIVE")
                .mission("Test Mission")
                .productStatus("AVAILABLE")
                .build();

    }



    @Test
    void testGetAllProducts_success() {

        List<ProductResponseDto> mockProducts = Arrays.asList(product1, product2);
        when(productService.getAllProducts()).thenReturn(mockProducts);


        ResponseEntity<ApiResponse> response = productController.getAllProducts();


        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());

        assertEquals("All Products Fetched", response.getBody().getMessage());

        List<?> data = (List<?>) response.getBody().getData();
        assertEquals(2, data.size());
        verify(productService, times(1)).getAllProducts();
    }

    @Test
    void testGetAllProducts_emptyList() {
        when(productService.getAllProducts()).thenReturn(List.of());

        ResponseEntity<ApiResponse> response = productController.getAllProducts();
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertEquals("All Products Fetched", response.getBody().getMessage());

        List<?> data = (List<?>) response.getBody().getData();
        assertTrue(data.isEmpty());
        verify(productService, times(1)).getAllProducts();
    }

    @Test
    void testGetProductById_success() {
        when(productService.getProductById(1L)).thenReturn(productDto);

        ResponseEntity<ApiResponse> response = productController.getProductById(1L);

        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertEquals(" product fetched sucessfully", response.getBody().getMessage());

        ProductDto data = (ProductDto) response.getBody().getData();
        assertEquals("Bullet X", data.getProductName());
        assertEquals("BX100", data.getModelCode());

        verify(productService, times(1)).getProductById(1L);
    }

    @Test
    void testGetProductById_notFound() {
        when(productService.getProductById(99L))
                .thenThrow(new ThreeDException("Product not found or is deleted"));

        ThreeDException ex = assertThrows(
                ThreeDException.class,
                () -> productController.getProductById(99L)
        );

        assertEquals("Product not found or is deleted", ex.getMessage());
        verify(productService, times(1)).getProductById(99L);
    }
    @Test
    void testCreateProduct_success() {
        String productData = "{\"productName\":\"Bullet Z\",\"modelCode\":\"BZ300\"}";
        String specifications = "[{\"label\":\"Caliber\",\"value\":\"7.62mm\"}]";
        String imagesMeta = "[{\"label\":\"Front View\",\"type\":\"JPG\"}]";

        MockMultipartFile mockFile =
                new MockMultipartFile("imageFiles", "bullet.jpg", MediaType.IMAGE_JPEG_VALUE, "test-image".getBytes());

        doNothing().when(productService).CreateProduct(productData, specifications, imagesMeta, List.of(mockFile));

        ResponseEntity<ApiResponse> response = productController.createProduct(productData, specifications, imagesMeta, List.of(mockFile));

        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertEquals("Product created successfully", response.getBody().getMessage());
        assertNull(response.getBody().getData());

        verify(productService, times(1))
                .CreateProduct(productData, specifications, imagesMeta, List.of(mockFile));
    }

    @Test
    void testCreateProduct_failure() {
        String productData = "invalid-json";
        String specifications = "[]";
        String imagesMeta = "[]";

        MockMultipartFile mockFile =
                new MockMultipartFile("imageFiles", "bullet.jpg", MediaType.IMAGE_JPEG_VALUE, "test-image".getBytes());

        doThrow(new ThreeDException("Failed to process input data"))
                .when(productService).CreateProduct(productData, specifications, imagesMeta, List.of(mockFile));

        ThreeDException ex = assertThrows(
                ThreeDException.class,
                () -> productController.createProduct(productData, specifications, imagesMeta, List.of(mockFile))
        );

        assertEquals("Failed to process input data", ex.getMessage());
        verify(productService, times(1))
                .CreateProduct(productData, specifications, imagesMeta, List.of(mockFile));
    }

    @Test
    void testApproveProduct_success() throws Exception {
        doNothing().when(productService).approveProduct(1L);

        ResponseEntity<ApiResponse> response = productController.approveProduct(1L);

        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertEquals("Product Approved Successfully", response.getBody().getMessage());
        assertNull(response.getBody().getData());

        verify(productService, times(1)).approveProduct(1L);

}
@Test
    void testRejectProduct_success(){
        doNothing().when(productService).rejectProduct(1L);
        ResponseEntity<ApiResponse> response=productController.rejectProduct(1L);
    assertNotNull(response);
    assertEquals(200, response.getStatusCodeValue());
    assertEquals("Product Rejected Successfully", response.getBody().getMessage());
    assertNull(response.getBody().getData());
    verify(productService, times(1)).rejectProduct(1L);


}

    @Test
    void testDeleteProduct_controller(){
        doNothing().when(productService).deleteProduct(1L);

        ResponseEntity<ApiResponse> response = productController.deleteProduct(1L);

        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertEquals(" Product Deleted sucessfully", response.getBody().getMessage());
        assertNull(response.getBody().getData());

        verify(productService, times(1)).deleteProduct(1L);
    }


}

