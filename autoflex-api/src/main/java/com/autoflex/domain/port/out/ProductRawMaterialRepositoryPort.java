package com.autoflex.domain.port.out;

import com.autoflex.domain.model.ProductRawMaterial;

import java.util.List;
import java.util.Optional;

public interface ProductRawMaterialRepositoryPort {

    List<ProductRawMaterial> findByProductId(Long productId);

    Optional<ProductRawMaterial> findById(Long id);

    Optional<ProductRawMaterial> findByProductIdAndRawMaterialId(Long productId, Long rawMaterialId);

    ProductRawMaterial save(ProductRawMaterial productRawMaterial);

    ProductRawMaterial update(ProductRawMaterial productRawMaterial);

    void deleteById(Long id);

    void deleteByProductId(Long productId);

    List<ProductRawMaterial> findAll();
}
