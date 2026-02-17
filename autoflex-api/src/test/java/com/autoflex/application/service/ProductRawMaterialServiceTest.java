package com.autoflex.application.service;

import com.autoflex.domain.exception.BusinessException;
import com.autoflex.domain.exception.ResourceNotFoundException;
import com.autoflex.domain.model.ProductRawMaterial;
import com.autoflex.domain.port.out.ProductRawMaterialRepositoryPort;
import com.autoflex.domain.port.out.ProductRepositoryPort;
import com.autoflex.domain.port.out.RawMaterialRepositoryPort;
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
class ProductRawMaterialServiceTest {

    @Mock
    ProductRawMaterialRepositoryPort productRawMaterialRepository;
    @Mock
    ProductRepositoryPort productRepository;
    @Mock
    RawMaterialRepositoryPort rawMaterialRepository;

    @InjectMocks
    ProductRawMaterialService service;

    @Nested
    @DisplayName("findByProductId")
    class FindByProductId {
        @Test
        @DisplayName("should return compositions for existing product")
        void shouldReturnCompositions() {
            when(productRepository.existsById(1L)).thenReturn(true);
            var prm = new ProductRawMaterial(1L, 1L, 2L, new BigDecimal("10"));
            when(productRawMaterialRepository.findByProductId(1L)).thenReturn(List.of(prm));

            var result = service.findByProductId(1L);

            assertEquals(1, result.size());
            assertEquals(new BigDecimal("10"), result.get(0).getQuantityNeeded());
        }

        @Test
        @DisplayName("should throw when product not found")
        void shouldThrowWhenProductNotFound() {
            when(productRepository.existsById(99L)).thenReturn(false);
            assertThrows(ResourceNotFoundException.class, () -> service.findByProductId(99L));
        }
    }

    @Nested
    @DisplayName("addRawMaterialToProduct")
    class AddRawMaterial {
        @Test
        @DisplayName("should add raw material to product")
        void shouldAdd() {
            when(productRepository.existsById(1L)).thenReturn(true);
            when(rawMaterialRepository.existsById(2L)).thenReturn(true);
            when(productRawMaterialRepository.findByProductIdAndRawMaterialId(1L, 2L))
                    .thenReturn(Optional.empty());

            var prm = new ProductRawMaterial();
            prm.setRawMaterialId(2L);
            prm.setQuantityNeeded(new BigDecimal("15"));

            var saved = new ProductRawMaterial(1L, 1L, 2L, new BigDecimal("15"));
            when(productRawMaterialRepository.save(any())).thenReturn(saved);

            var result = service.addRawMaterialToProduct(1L, prm);

            assertEquals(1L, result.getProductId());
            assertEquals(2L, result.getRawMaterialId());
            verify(productRawMaterialRepository).save(prm);
        }

        @Test
        @DisplayName("should throw when product not found")
        void shouldThrowWhenProductNotFound() {
            when(productRepository.existsById(99L)).thenReturn(false);
            var prm = new ProductRawMaterial();
            prm.setRawMaterialId(1L);
            assertThrows(ResourceNotFoundException.class,
                    () -> service.addRawMaterialToProduct(99L, prm));
        }

        @Test
        @DisplayName("should throw when raw material not found")
        void shouldThrowWhenRawMaterialNotFound() {
            when(productRepository.existsById(1L)).thenReturn(true);
            when(rawMaterialRepository.existsById(99L)).thenReturn(false);
            var prm = new ProductRawMaterial();
            prm.setRawMaterialId(99L);
            assertThrows(ResourceNotFoundException.class,
                    () -> service.addRawMaterialToProduct(1L, prm));
        }

        @Test
        @DisplayName("should throw when already associated")
        void shouldThrowWhenDuplicate() {
            when(productRepository.existsById(1L)).thenReturn(true);
            when(rawMaterialRepository.existsById(2L)).thenReturn(true);
            when(productRawMaterialRepository.findByProductIdAndRawMaterialId(1L, 2L))
                    .thenReturn(Optional.of(new ProductRawMaterial(1L, 1L, 2L, new BigDecimal("10"))));

            var prm = new ProductRawMaterial();
            prm.setRawMaterialId(2L);
            prm.setQuantityNeeded(new BigDecimal("5"));

            assertThrows(BusinessException.class,
                    () -> service.addRawMaterialToProduct(1L, prm));
            verify(productRawMaterialRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("delete")
    class DeleteComposition {
        @Test
        @DisplayName("should delete when belongs to product")
        void shouldDelete() {
            var existing = new ProductRawMaterial(1L, 1L, 2L, new BigDecimal("10"));
            when(productRawMaterialRepository.findById(1L)).thenReturn(Optional.of(existing));

            service.delete(1L, 1L);
            verify(productRawMaterialRepository).deleteById(1L);
        }

        @Test
        @DisplayName("should throw when does not belong to product")
        void shouldThrowWhenWrongProduct() {
            var existing = new ProductRawMaterial(1L, 5L, 2L, new BigDecimal("10"));
            when(productRawMaterialRepository.findById(1L)).thenReturn(Optional.of(existing));

            assertThrows(BusinessException.class, () -> service.delete(1L, 1L));
            verify(productRawMaterialRepository, never()).deleteById(any());
        }
    }
}
