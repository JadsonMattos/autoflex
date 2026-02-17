package com.autoflex.adapter.out.persistence.mapper;

import com.autoflex.adapter.out.persistence.entity.ProductEntity;
import com.autoflex.domain.model.Product;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class ProductMapper {

    public Product toDomain(ProductEntity entity) {
        if (entity == null) return null;
        return new Product(entity.getId(), entity.getName(), entity.getValue());
    }

    public ProductEntity toEntity(Product domain) {
        if (domain == null) return null;
        ProductEntity entity = new ProductEntity();
        entity.setId(domain.getId());
        entity.setName(domain.getName());
        entity.setValue(domain.getValue());
        return entity;
    }

    public void updateEntity(ProductEntity entity, Product domain) {
        entity.setName(domain.getName());
        entity.setValue(domain.getValue());
    }
}
