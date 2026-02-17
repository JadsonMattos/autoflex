package com.autoflex.adapter.out.persistence.repository.panache;

import com.autoflex.adapter.out.persistence.entity.ProductRawMaterialEntity;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class ProductRawMaterialPanacheRepository implements PanacheRepository<ProductRawMaterialEntity> {
}
