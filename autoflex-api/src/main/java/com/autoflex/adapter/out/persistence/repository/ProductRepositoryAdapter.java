package com.autoflex.adapter.out.persistence.repository;

import com.autoflex.adapter.out.persistence.mapper.ProductMapper;
import com.autoflex.adapter.out.persistence.repository.panache.ProductPanacheRepository;
import com.autoflex.domain.exception.ResourceNotFoundException;
import com.autoflex.domain.model.Product;
import com.autoflex.domain.port.out.ProductRepositoryPort;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class ProductRepositoryAdapter implements ProductRepositoryPort {

    @Inject
    ProductPanacheRepository panacheRepo;

    @Inject
    ProductMapper mapper;

    @Override
    public List<Product> findAll() {
        return panacheRepo.listAll().stream().map(mapper::toDomain).toList();
    }

    @Override
    public Optional<Product> findById(Long id) {
        return panacheRepo.find("id", id).firstResultOptional().map(mapper::toDomain);
    }

    @Override
    @Transactional
    public Product save(Product product) {
        var entity = mapper.toEntity(product);
        panacheRepo.persist(entity);
        return mapper.toDomain(entity);
    }

    @Override
    @Transactional
    public Product update(Product product) {
        var entity = panacheRepo.find("id", product.getId()).firstResult();
        if (entity == null) {
            throw new ResourceNotFoundException("Product", product.getId());
        }
        mapper.updateEntity(entity, product);
        panacheRepo.persist(entity);
        return mapper.toDomain(entity);
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        panacheRepo.delete("id", id);
    }

    @Override
    public boolean existsById(Long id) {
        return panacheRepo.count("id", id) > 0;
    }
}
