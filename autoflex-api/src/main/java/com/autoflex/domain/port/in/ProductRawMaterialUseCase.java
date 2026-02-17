package com.autoflex.domain.port.in;

import com.autoflex.domain.model.ProductRawMaterial;

import java.util.List;

public interface ProductRawMaterialUseCase {

    List<ProductRawMaterial> findByProductId(Long productId);

    ProductRawMaterial addRawMaterialToProduct(Long productId, ProductRawMaterial productRawMaterial);

    ProductRawMaterial update(Long productId, Long id, ProductRawMaterial productRawMaterial);

    void delete(Long productId, Long id);
}
