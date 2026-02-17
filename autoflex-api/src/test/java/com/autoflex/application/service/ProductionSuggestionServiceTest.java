package com.autoflex.application.service;

import com.autoflex.domain.model.Product;
import com.autoflex.domain.model.ProductRawMaterial;
import com.autoflex.domain.model.RawMaterial;
import com.autoflex.domain.port.out.ProductRawMaterialRepositoryPort;
import com.autoflex.domain.port.out.ProductRepositoryPort;
import com.autoflex.domain.port.out.RawMaterialRepositoryPort;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductionSuggestionServiceTest {

    @Mock
    ProductRepositoryPort productRepository;
    @Mock
    RawMaterialRepositoryPort rawMaterialRepository;
    @Mock
    ProductRawMaterialRepositoryPort productRawMaterialRepository;

    @InjectMocks
    ProductionSuggestionService service;

    @Test
    @DisplayName("should return empty suggestion when no products")
    void shouldReturnEmptyWhenNoProducts() {
        when(productRepository.findAll()).thenReturn(Collections.emptyList());
        when(rawMaterialRepository.findAll()).thenReturn(Collections.emptyList());
        when(productRawMaterialRepository.findAll()).thenReturn(Collections.emptyList());

        var result = service.calculateSuggestion();

        assertTrue(result.getItems().isEmpty());
        assertEquals(BigDecimal.ZERO, result.getGrandTotal());
    }

    @Test
    @DisplayName("should return empty when products have no composition")
    void shouldReturnEmptyWhenNoComposition() {
        when(productRepository.findAll()).thenReturn(List.of(
                new Product(1L, "Product A", new BigDecimal("100"))
        ));
        when(rawMaterialRepository.findAll()).thenReturn(List.of(
                new RawMaterial(1L, "Material X", new BigDecimal("500"))
        ));
        when(productRawMaterialRepository.findAll()).thenReturn(Collections.emptyList());

        var result = service.calculateSuggestion();

        assertTrue(result.getItems().isEmpty());
    }

    @Test
    @DisplayName("should calculate correct quantity for single product")
    void shouldCalculateForSingleProduct() {
        when(productRepository.findAll()).thenReturn(List.of(
                new Product(1L, "Product A", new BigDecimal("100"))
        ));
        when(rawMaterialRepository.findAll()).thenReturn(List.of(
                new RawMaterial(1L, "Resin", new BigDecimal("500")),
                new RawMaterial(2L, "Ink", new BigDecimal("200"))
        ));
        when(productRawMaterialRepository.findAll()).thenReturn(List.of(
                new ProductRawMaterial(1L, 1L, 1L, new BigDecimal("10")),
                new ProductRawMaterial(2L, 1L, 2L, new BigDecimal("5"))
        ));

        var result = service.calculateSuggestion();

        assertEquals(1, result.getItems().size());
        // Resin: 500/10 = 50, Ink: 200/5 = 40 → min = 40
        assertEquals(40, result.getItems().get(0).getQuantity());
        // 40 * 100 = 4000
        assertEquals(0, new BigDecimal("4000").compareTo(result.getItems().get(0).getTotalValue()));
        assertEquals(0, new BigDecimal("4000").compareTo(result.getGrandTotal()));
    }

    @Test
    @DisplayName("should prioritize highest value product (greedy)")
    void shouldPrioritizeHighestValue() {
        var premium = new Product(1L, "Premium", new BigDecimal("250"));
        var standard = new Product(2L, "Standard", new BigDecimal("100"));

        when(productRepository.findAll()).thenReturn(List.of(standard, premium));
        when(rawMaterialRepository.findAll()).thenReturn(List.of(
                new RawMaterial(1L, "Resin", new BigDecimal("1000")),
                new RawMaterial(2L, "Ink", new BigDecimal("500"))
        ));
        when(productRawMaterialRepository.findAll()).thenReturn(List.of(
                // Premium needs 20 Resin + 5 Ink
                new ProductRawMaterial(1L, 1L, 1L, new BigDecimal("20")),
                new ProductRawMaterial(2L, 1L, 2L, new BigDecimal("5")),
                // Standard needs 10 Resin + 3 Ink
                new ProductRawMaterial(3L, 2L, 1L, new BigDecimal("10")),
                new ProductRawMaterial(4L, 2L, 2L, new BigDecimal("3"))
        ));

        var result = service.calculateSuggestion();

        // Premium first: Resin 1000/20=50, Ink 500/5=100 → min=50
        // After: Resin=0, Ink=250
        // Standard: Resin 0/10=0 → can't produce
        assertEquals(1, result.getItems().size());
        assertEquals("Premium", result.getItems().get(0).getProduct().getName());
        assertEquals(50, result.getItems().get(0).getQuantity());
        // 50 * 250 = 12500
        assertEquals(0, new BigDecimal("12500").compareTo(result.getGrandTotal()));
    }

    @Test
    @DisplayName("should produce multiple products when stock allows")
    void shouldProduceMultipleProducts() {
        var expensive = new Product(1L, "Expensive", new BigDecimal("200"));
        var cheap = new Product(2L, "Cheap", new BigDecimal("50"));

        when(productRepository.findAll()).thenReturn(List.of(cheap, expensive));
        when(rawMaterialRepository.findAll()).thenReturn(List.of(
                new RawMaterial(1L, "Resin", new BigDecimal("1000")),
                new RawMaterial(2L, "Ink", new BigDecimal("100"))
        ));
        when(productRawMaterialRepository.findAll()).thenReturn(List.of(
                // Expensive: 10 Resin + 5 Ink
                new ProductRawMaterial(1L, 1L, 1L, new BigDecimal("10")),
                new ProductRawMaterial(2L, 1L, 2L, new BigDecimal("5")),
                // Cheap: 20 Resin (no Ink)
                new ProductRawMaterial(3L, 2L, 1L, new BigDecimal("20"))
        ));

        var result = service.calculateSuggestion();

        // Expensive first: Resin 1000/10=100, Ink 100/5=20 → min=20
        // After: Resin=800, Ink=0
        // Cheap: Resin 800/20=40 (no Ink needed) → 40
        assertEquals(2, result.getItems().size());
        assertEquals("Expensive", result.getItems().get(0).getProduct().getName());
        assertEquals(20, result.getItems().get(0).getQuantity());
        assertEquals("Cheap", result.getItems().get(1).getProduct().getName());
        assertEquals(40, result.getItems().get(1).getQuantity());
        // 20*200 + 40*50 = 4000+2000 = 6000
        assertEquals(0, new BigDecimal("6000").compareTo(result.getGrandTotal()));
    }

    @Test
    @DisplayName("should return empty when stock is zero")
    void shouldReturnEmptyWhenZeroStock() {
        when(productRepository.findAll()).thenReturn(List.of(
                new Product(1L, "Product A", new BigDecimal("100"))
        ));
        when(rawMaterialRepository.findAll()).thenReturn(List.of(
                new RawMaterial(1L, "Resin", BigDecimal.ZERO)
        ));
        when(productRawMaterialRepository.findAll()).thenReturn(List.of(
                new ProductRawMaterial(1L, 1L, 1L, new BigDecimal("10"))
        ));

        var result = service.calculateSuggestion();

        assertTrue(result.getItems().isEmpty());
        assertEquals(BigDecimal.ZERO, result.getGrandTotal());
    }
}
