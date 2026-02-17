package com.autoflex.adapter.out.persistence.mapper;

import com.autoflex.adapter.out.persistence.entity.RawMaterialEntity;
import com.autoflex.domain.model.RawMaterial;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class RawMaterialMapper {

    public RawMaterial toDomain(RawMaterialEntity entity) {
        if (entity == null) return null;
        return new RawMaterial(entity.getId(), entity.getName(), entity.getStockQuantity());
    }

    public RawMaterialEntity toEntity(RawMaterial domain) {
        if (domain == null) return null;
        RawMaterialEntity entity = new RawMaterialEntity();
        entity.setId(domain.getId());
        entity.setName(domain.getName());
        entity.setStockQuantity(domain.getStockQuantity());
        return entity;
    }

    public void updateEntity(RawMaterialEntity entity, RawMaterial domain) {
        entity.setName(domain.getName());
        entity.setStockQuantity(domain.getStockQuantity());
    }
}
