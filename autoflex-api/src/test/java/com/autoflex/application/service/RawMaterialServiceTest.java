package com.autoflex.application.service;

import com.autoflex.domain.exception.ResourceNotFoundException;
import com.autoflex.domain.model.RawMaterial;
import com.autoflex.domain.port.out.RawMaterialRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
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
class RawMaterialServiceTest {

    @Mock
    RawMaterialRepositoryPort rawMaterialRepository;

    @InjectMocks
    RawMaterialService rawMaterialService;

    private RawMaterial sampleMaterial;

    @BeforeEach
    void setUp() {
        sampleMaterial = new RawMaterial(1L, "LDPE Resin", new BigDecimal("5000.0000"));
    }

    @Test
    @DisplayName("findAll should return all raw materials")
    void findAllShouldReturnAll() {
        when(rawMaterialRepository.findAll()).thenReturn(List.of(sampleMaterial));
        var result = rawMaterialService.findAll();
        assertEquals(1, result.size());
        assertEquals("LDPE Resin", result.get(0).getName());
    }

    @Test
    @DisplayName("findById should return raw material when found")
    void findByIdShouldReturnWhenFound() {
        when(rawMaterialRepository.findById(1L)).thenReturn(Optional.of(sampleMaterial));
        var result = rawMaterialService.findById(1L);
        assertEquals("LDPE Resin", result.getName());
    }

    @Test
    @DisplayName("findById should throw when not found")
    void findByIdShouldThrowWhenNotFound() {
        when(rawMaterialRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> rawMaterialService.findById(99L));
    }

    @Test
    @DisplayName("create should save and return raw material")
    void createShouldSave() {
        var newMaterial = new RawMaterial(null, "Ink Pigment", new BigDecimal("1000"));
        var saved = new RawMaterial(2L, "Ink Pigment", new BigDecimal("1000"));
        when(rawMaterialRepository.save(any())).thenReturn(saved);

        var result = rawMaterialService.create(newMaterial);
        assertEquals(2L, result.getId());
        verify(rawMaterialRepository).save(newMaterial);
    }

    @Test
    @DisplayName("update should update when exists")
    void updateShouldWork() {
        var updated = new RawMaterial(1L, "Updated Resin", new BigDecimal("3000"));
        when(rawMaterialRepository.existsById(1L)).thenReturn(true);
        when(rawMaterialRepository.update(any())).thenReturn(updated);

        var result = rawMaterialService.update(1L, new RawMaterial(null, "Updated Resin", new BigDecimal("3000")));
        assertEquals("Updated Resin", result.getName());
    }

    @Test
    @DisplayName("update should throw when not exists")
    void updateShouldThrowWhenNotExists() {
        when(rawMaterialRepository.existsById(99L)).thenReturn(false);
        assertThrows(ResourceNotFoundException.class,
                () -> rawMaterialService.update(99L, sampleMaterial));
    }

    @Test
    @DisplayName("delete should delete when exists")
    void deleteShouldWork() {
        when(rawMaterialRepository.existsById(1L)).thenReturn(true);
        rawMaterialService.delete(1L);
        verify(rawMaterialRepository).deleteById(1L);
    }

    @Test
    @DisplayName("delete should throw when not exists")
    void deleteShouldThrowWhenNotExists() {
        when(rawMaterialRepository.existsById(99L)).thenReturn(false);
        assertThrows(ResourceNotFoundException.class, () -> rawMaterialService.delete(99L));
    }
}
