package com.autoflex.application.service;

import com.autoflex.domain.exception.ResourceNotFoundException;
import com.autoflex.domain.model.Product;
import com.autoflex.domain.port.out.ProductRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    ProductRepositoryPort productRepository;

    @InjectMocks
    ProductService productService;

    private Product sampleProduct;

    @BeforeEach
    void setUp() {
        sampleProduct = new Product(1L, "Premium Package", new BigDecimal("250.00"));
    }

    @Nested
    @DisplayName("findAll")
    class FindAll {
        @Test
        @DisplayName("should return all products")
        void shouldReturnAllProducts() {
            var products = List.of(
                    sampleProduct,
                    new Product(2L, "Standard Package", new BigDecimal("100.00"))
            );
            when(productRepository.findAll()).thenReturn(products);

            var result = productService.findAll();

            assertEquals(2, result.size());
            assertEquals("Premium Package", result.get(0).getName());
            verify(productRepository).findAll();
        }

        @Test
        @DisplayName("should return empty list when no products")
        void shouldReturnEmptyList() {
            when(productRepository.findAll()).thenReturn(List.of());

            var result = productService.findAll();

            assertTrue(result.isEmpty());
        }
    }

    @Nested
    @DisplayName("findById")
    class FindById {
        @Test
        @DisplayName("should return product when found")
        void shouldReturnProductWhenFound() {
            when(productRepository.findById(1L)).thenReturn(Optional.of(sampleProduct));

            var result = productService.findById(1L);

            assertEquals("Premium Package", result.getName());
            assertEquals(new BigDecimal("250.00"), result.getValue());
        }

        @Test
        @DisplayName("should throw ResourceNotFoundException when not found")
        void shouldThrowWhenNotFound() {
            when(productRepository.findById(99L)).thenReturn(Optional.empty());

            assertThrows(ResourceNotFoundException.class,
                    () -> productService.findById(99L));
        }
    }

    @Nested
    @DisplayName("create")
    class Create {
        @Test
        @DisplayName("should create and return product")
        void shouldCreateProduct() {
            var newProduct = new Product(null, "Economy Package", new BigDecimal("50.00"));
            var saved = new Product(3L, "Economy Package", new BigDecimal("50.00"));
            when(productRepository.save(any())).thenReturn(saved);

            var result = productService.create(newProduct);

            assertEquals(3L, result.getId());
            assertEquals("Economy Package", result.getName());
            verify(productRepository).save(newProduct);
        }
    }

    @Nested
    @DisplayName("update")
    class Update {
        @Test
        @DisplayName("should update product when exists")
        void shouldUpdateWhenExists() {
            var updated = new Product(1L, "Updated Name", new BigDecimal("300.00"));
            when(productRepository.existsById(1L)).thenReturn(true);
            when(productRepository.update(any())).thenReturn(updated);

            var result = productService.update(1L,
                    new Product(null, "Updated Name", new BigDecimal("300.00")));

            assertEquals("Updated Name", result.getName());
            assertEquals(new BigDecimal("300.00"), result.getValue());
        }

        @Test
        @DisplayName("should throw ResourceNotFoundException when not exists")
        void shouldThrowWhenNotExists() {
            when(productRepository.existsById(99L)).thenReturn(false);

            assertThrows(ResourceNotFoundException.class,
                    () -> productService.update(99L, sampleProduct));
            verify(productRepository, never()).update(any());
        }
    }

    @Nested
    @DisplayName("delete")
    class Delete {
        @Test
        @DisplayName("should delete product when exists")
        void shouldDeleteWhenExists() {
            when(productRepository.existsById(1L)).thenReturn(true);

            productService.delete(1L);

            verify(productRepository).deleteById(1L);
        }

        @Test
        @DisplayName("should throw ResourceNotFoundException when not exists")
        void shouldThrowWhenNotExists() {
            when(productRepository.existsById(99L)).thenReturn(false);

            assertThrows(ResourceNotFoundException.class,
                    () -> productService.delete(99L));
            verify(productRepository, never()).deleteById(any());
        }
    }
}
