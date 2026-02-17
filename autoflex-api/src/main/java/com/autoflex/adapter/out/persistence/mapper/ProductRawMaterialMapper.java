package com.autoflex.adapter.out.persistence.mapper;

import com.autoflex.adapter.out.persistence.entity.ProductRawMaterialEntity;
import com.autoflex.domain.model.ProductRawMaterial;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class ProductRawMaterialMapper {

    public ProductRawMaterial toDomain(ProductRawMaterialEntity entity) {
        if (entity == null) return null;
        ProductRawMaterial domain = new ProductRawMaterial(
                entity.getId(),
                entity.getProduct().getId(),
                entity.getRawMaterial().getId(),
                entity.getQuantityNeeded()
        );
        domain.setRawMaterialName(entity.getRawMaterial().getName());
        return domain;
    }
}
