package com.autoflex.adapter.out.persistence.repository;

import com.autoflex.adapter.out.persistence.entity.ProductEntity;
import com.autoflex.adapter.out.persistence.entity.RawMaterialEntity;
import com.autoflex.adapter.out.persistence.entity.ProductRawMaterialEntity;
import com.autoflex.adapter.out.persistence.mapper.ProductRawMaterialMapper;
import com.autoflex.adapter.out.persistence.repository.panache.ProductRawMaterialPanacheRepository;
import com.autoflex.domain.exception.ResourceNotFoundException;
import com.autoflex.domain.model.ProductRawMaterial;
import com.autoflex.domain.port.out.ProductRawMaterialRepositoryPort;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;

import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class ProductRawMaterialRepositoryAdapter implements ProductRawMaterialRepositoryPort {

    @Inject
    ProductRawMaterialPanacheRepository panacheRepo;

    @Inject
    ProductRawMaterialMapper mapper;

    @Inject
    EntityManager em;

    @Override
    public List<ProductRawMaterial> findByProductId(Long productId) {
        return panacheRepo.find("product.id", productId).list().stream()
                .map(mapper::toDomain).toList();
    }

    @Override
    public Optional<ProductRawMaterial> findById(Long id) {
        return panacheRepo.find("id", id).firstResultOptional().map(mapper::toDomain);
    }

    @Override
    public Optional<ProductRawMaterial> findByProductIdAndRawMaterialId(Long productId, Long rawMaterialId) {
        return panacheRepo.find("product.id = ?1 and rawMaterial.id = ?2", productId, rawMaterialId)
                .firstResultOptional()
                .map(mapper::toDomain);
    }

    @Override
    @Transactional
    public ProductRawMaterial save(ProductRawMaterial domain) {
        ProductRawMaterialEntity entity = new ProductRawMaterialEntity();
        entity.setProduct(em.getReference(ProductEntity.class, domain.getProductId()));
        entity.setRawMaterial(em.getReference(RawMaterialEntity.class, domain.getRawMaterialId()));
        entity.setQuantityNeeded(domain.getQuantityNeeded());
        panacheRepo.persist(entity);
        return mapper.toDomain(entity);
    }

    @Override
    @Transactional
    public ProductRawMaterial update(ProductRawMaterial domain) {
        var entity = panacheRepo.find("id", domain.getId()).firstResult();
        if (entity == null) {
            throw new ResourceNotFoundException("ProductRawMaterial", domain.getId());
        }
        entity.setQuantityNeeded(domain.getQuantityNeeded());
        if (domain.getRawMaterialId() != null) {
            entity.setRawMaterial(em.getReference(RawMaterialEntity.class, domain.getRawMaterialId()));
        }
        panacheRepo.persist(entity);
        return mapper.toDomain(entity);
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        panacheRepo.delete("id", id);
    }

    @Override
    @Transactional
    public void deleteByProductId(Long productId) {
        panacheRepo.delete("product.id", productId);
    }

    @Override
    public List<ProductRawMaterial> findAll() {
        return panacheRepo.listAll().stream().map(mapper::toDomain).toList();
    }
}
