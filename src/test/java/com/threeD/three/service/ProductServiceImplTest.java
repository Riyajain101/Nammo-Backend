package com.threeD.three.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.threeD.three.dto.*;
import com.threeD.three.entity.Product;
import com.threeD.three.enums.CaliberType;
import com.threeD.three.enums.ProductStatus;
import com.threeD.three.exception.ThreeDException;
import com.threeD.three.repo.ProductRepo;
import com.threeD.three.service.impl.ProductServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDate;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProductServiceImplTest {

    @Mock
    private ProductRepo productRepo;

    @InjectMocks
    private ProductServiceImpl productService;

    private Product product1;
    private Product product2;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        product1 = new Product();
        product1.setId(1L);
        product1.setProductName("Bullet X");
        product1.setModelCode("BX100");
        product1.setCaliber(CaliberType.SMALL_CALIBER);
        product1.setActive(true);
        product1.setProductStatus(ProductStatus.PENDING);

        product1.setDeleted(false);
        product1.setSpecifications(new ArrayList<>());
        product1.setImages(new ArrayList<>());
        product1.setAnimations(new ArrayList<>());

        product2 = new Product();
        product2.setId(2L);
        product2.setProductName("Bullet Y");
        product2.setModelCode("BY200");
        product2.setCaliber(CaliberType.LARGE_CALIBER);
        product2.setActive(true);
        product2.setProductStatus(ProductStatus.PENDING);

        product2.setDeleted(false);
        product1.setSpecifications(new ArrayList<>());
        product1.setImages(new ArrayList<>());
        product1.setAnimations(new ArrayList<>());
    }

    @Test
    void testGetAllProducts_success() {

        when(productRepo.findByIsDeletedFalseAndIsActiveTrue())
                .thenReturn(Arrays.asList(product1, product2));

        List<ProductResponseDto> result = productService.getAllProducts();

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("Bullet X", result.get(0).getProductName());
        assertEquals("Bullet Y", result.get(1).getProductName());

        verify(productRepo, times(1)).findByIsDeletedFalseAndIsActiveTrue();
    }

    @Test
    void testGetAllProducts_emptyList() {
        when(productRepo.findByIsDeletedFalseAndIsActiveTrue())
                .thenReturn(List.of());

        List<ProductResponseDto> result = productService.getAllProducts();


        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(productRepo, times(1)).findByIsDeletedFalseAndIsActiveTrue();
    }

    @Test
    void testGetProductById_success() {
        when(productRepo.findByIdAndIsDeletedFalseAndIsActiveTrue(1L))
                .thenReturn(Optional.of(product1));

        ProductDto result = productService.getProductById(1L);

        assertNotNull(result);
        assertEquals("Bullet X", result.getProductName());
        assertEquals("BX100", result.getModelCode());

        verify(productRepo, times(1)).findByIdAndIsDeletedFalseAndIsActiveTrue(1L);
    }

    @Test
    void testGetProductById_notFound() {

        when(productRepo.findByIdAndIsDeletedFalseAndIsActiveTrue(99L))
                .thenReturn(Optional.empty());

        ThreeDException ex = assertThrows(
                ThreeDException.class,
                () -> productService.getProductById(99L)
        );

        assertEquals("Product not found or is deleted", ex.getMessage());
        verify(productRepo, times(1)).findByIdAndIsDeletedFalseAndIsActiveTrue(99L);
    }

    @Test
    void testCreateProduct_success() throws JsonProcessingException {
        ProductRequestDto dto = ProductRequestDto.builder()
                .productName("Bullet Z")
                .modelCode("BZ300")
                .caliber(CaliberType.SMALL_CALIBER)
                .status("ACTIVE")
                .isLeadFree(true)
                .isHasVariant(false)
                .specifications(List.of(ProductSpecificationDto.builder()
                        .label("Caliber")
                        .value("7.62mm")
                        .build()))
                .images(List.of(ProductImageDto.builder()
                        .label("Front View")
                        .type("JPG")
                        .imageData("dGVzdC1pbWFnZQ==")
                        .build()))
                .animations(List.of(ProductAnimationDto.builder()
                        .animationUrl("http://example.com/anim")
                        .animationType("3D")
                        .uploadedAt(LocalDate.now())
                        .build()))
                .extraDetails(Map.of("key1", "value1"))
                .build();

        when(productRepo.existsByModelCode("BZ300")).thenReturn(false);
        when(productRepo.save(any(Product.class))).thenAnswer(invocation -> invocation.getArgument(0));

        assertDoesNotThrow(() -> productService.addProduct(dto));

        verify(productRepo, times(1)).save(any(Product.class));
    }

    @Test
    void testCreateProduct_nullDto() {
        ThreeDException ex = assertThrows(
                ThreeDException.class,
                () -> productService.addProduct(null)
        );

        assertEquals("Product data must not be null", ex.getMessage());
        verify(productRepo, never()).save(any(Product.class));
    }

    @Test
    void testCreateProduct_futureCreatedDate() {
        ProductRequestDto dto = ProductRequestDto.builder()
                .productName("Future Bullet")
                .modelCode("FB100")
                .createdAt(LocalDate.now().plusDays(1))
                .build();

        ThreeDException ex = assertThrows(
                ThreeDException.class,
                () -> productService.addProduct(dto)
        );

        assertEquals("Created date cannot be in the future", ex.getMessage());
        verify(productRepo, never()).save(any(Product.class));
    }

    @Test
    void testCreateProduct_duplicateModelCode() {
        ProductRequestDto dto = ProductRequestDto.builder()
                .productName("Duplicate Bullet")
                .modelCode("BX100")
                .build();

        when(productRepo.existsByModelCode("BX100")).thenReturn(true);

        ThreeDException ex = assertThrows(
                ThreeDException.class,
                () -> productService.addProduct(dto)
        );

        assertEquals("A product with the same model code already exists", ex.getMessage());
        verify(productRepo, never()).save(any(Product.class));
    }

    @Test
    void testCreateProduct_futureAnimationDate() {
        ProductRequestDto dto = ProductRequestDto.builder()
                .productName("Bullet Anim")
                .modelCode("BA100")
                .animations(List.of(ProductAnimationDto.builder()
                        .animationUrl("http://example.com/anim")
                        .animationType("3D")
                        .uploadedAt(LocalDate.now().plusDays(1))
                        .build()))
                .build();

        when(productRepo.existsByModelCode("BA100")).thenReturn(false);

        ThreeDException ex = assertThrows(
                ThreeDException.class,
                () -> productService.addProduct(dto)
        );

        assertEquals("Uploaded date must not be in the future for animation", ex.getMessage());
        verify(productRepo, never()).save(any(Product.class));
    }

    @Test
    void testApproveProduct_success() {


        when(productRepo.findByIdAndIsDeletedFalseAndIsActiveTrue(1L))
                .thenReturn(Optional.of(product1));
        when(productRepo.save(any(Product.class))).thenAnswer(invocation -> invocation.getArgument(0));


        productService.approveProduct(1L);

        assertEquals(ProductStatus.APPROVED, product1.getProductStatus());
        assertNotNull(product1.getUpdatedAt());
        verify(productRepo, times(1)).findByIdAndIsDeletedFalseAndIsActiveTrue(1L);
        verify(productRepo, times(1)).save(product1);
    }

    @Test
    void testApproveProduct_alreadyApproved() {
        Product product = new Product();
        product.setId(1L);
        product.setProductStatus(ProductStatus.APPROVED);
        product.setActive(true);
        product.setDeleted(false);

        when(productRepo.findByIdAndIsDeletedFalseAndIsActiveTrue(1L))
                .thenReturn(Optional.of(product));

        ThreeDException exception = assertThrows(ThreeDException.class,
                () -> productService.approveProduct(1L));
        assertEquals("Product is already approved", exception.getMessage());

        verify(productRepo, times(1)).findByIdAndIsDeletedFalseAndIsActiveTrue(1L);
        verify(productRepo, never()).save(any());
    }

    @Test
    void testApproveProduct_notFound() {
        when(productRepo.findByIdAndIsDeletedFalseAndIsActiveTrue(1L))
                .thenReturn(Optional.empty());


        ThreeDException exception = assertThrows(ThreeDException.class,
                () -> productService.approveProduct(1L));
        assertEquals("Product not found", exception.getMessage());

        verify(productRepo, times(1)).findByIdAndIsDeletedFalseAndIsActiveTrue(1L);
        verify(productRepo, never()).save(any());
    }

    @Test
    void testRejectProduct_success() {
        when(productRepo.findByIdAndIsDeletedFalse(1L))
                .thenReturn(Optional.of(product1));
        when(productRepo.save(any(Product.class))).thenAnswer(invocation -> invocation.getArgument(0));

        productService.rejectProduct(1L);

        assertEquals(ProductStatus.REJECTED, product1.getProductStatus());
        assertNotNull(product1.getUpdatedAt());
        verify(productRepo, times(1)).findByIdAndIsDeletedFalse(1L);
        verify(productRepo, times(1)).save(product1);
    }

    @Test
    void testRejectProduct_alreadyReject() {
        Product product = new Product();
        product.setId(1L);
        product.setProductStatus(ProductStatus.REJECTED);
        product.setActive(true);
        product.setDeleted(false);

        when(productRepo.findByIdAndIsDeletedFalse(1L))
                .thenReturn(Optional.of(product));

        ThreeDException exception = assertThrows(ThreeDException.class,
                () -> productService.rejectProduct(1L));
        assertEquals("Product is already rejected", exception.getMessage());

        verify(productRepo, times(1)).findByIdAndIsDeletedFalse(1L);
        verify(productRepo, never()).save(any());
    }

    @Test
    void testRejectProduct_notFound() {
        when(productRepo.findByIdAndIsDeletedFalseAndIsActiveTrue(1L))
                .thenReturn(Optional.empty());

        ThreeDException exception = assertThrows(ThreeDException.class,
                () -> productService.approveProduct(1L));
        assertEquals("Product not found", exception.getMessage());

        verify(productRepo, times(1)).findByIdAndIsDeletedFalseAndIsActiveTrue(1L);
        verify(productRepo, never()).save(any());
    }

    @Test
    void testDeleteProduct_success() {


        when(productRepo.findByIdAndIsDeletedFalse(1L))
                .thenReturn(Optional.of(product1));
        when(productRepo.save(any(Product.class))).thenAnswer(invocation -> invocation.getArgument(0));
        productService.deleteProduct(1L);

        assertTrue(product1.isDeleted());
        verify(productRepo, times(1)).findByIdAndIsDeletedFalse(1L);
        verify(productRepo, times(1)).save(product1);
    }

    @Test
    void testDeleteProduct_notFound() {

        when(productRepo.findByIdAndIsDeletedFalse(1L))
                .thenReturn(Optional.empty());

        ThreeDException exception = assertThrows(ThreeDException.class,
                () -> productService.deleteProduct(1L));
        assertEquals("Product not found or already deleted", exception.getMessage());

        verify(productRepo, times(1)).findByIdAndIsDeletedFalse(1L);
        verify(productRepo, never()).save(any());
    }


}
