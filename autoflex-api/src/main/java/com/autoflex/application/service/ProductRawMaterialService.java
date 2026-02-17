package com.autoflex.application.service;

import com.autoflex.domain.exception.BusinessException;
import com.autoflex.domain.exception.ResourceNotFoundException;
import com.autoflex.domain.model.ProductRawMaterial;
import com.autoflex.domain.port.in.ProductRawMaterialUseCase;
import com.autoflex.domain.port.out.ProductRawMaterialRepositoryPort;
import com.autoflex.domain.port.out.ProductRepositoryPort;
import com.autoflex.domain.port.out.RawMaterialRepositoryPort;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.util.List;

@ApplicationScoped
public class ProductRawMaterialService implements ProductRawMaterialUseCase {

    @Inject
    ProductRawMaterialRepositoryPort productRawMaterialRepository;

    @Inject
    ProductRepositoryPort productRepository;

    @Inject
    RawMaterialRepositoryPort rawMaterialRepository;

    @Override
    public List<ProductRawMaterial> findByProductId(Long productId) {
        if (!productRepository.existsById(productId)) {
            throw new ResourceNotFoundException("Product", productId);
        }
        return productRawMaterialRepository.findByProductId(productId);
    }

    @Override
    @Transactional
    public ProductRawMaterial addRawMaterialToProduct(Long productId, ProductRawMaterial prm) {
        if (!productRepository.existsById(productId)) {
            throw new ResourceNotFoundException("Product", productId);
        }
        if (!rawMaterialRepository.existsById(prm.getRawMaterialId())) {
            throw new ResourceNotFoundException("RawMaterial", prm.getRawMaterialId());
        }

        var existing = productRawMaterialRepository
                .findByProductIdAndRawMaterialId(productId, prm.getRawMaterialId());
        if (existing.isPresent()) {
            throw new BusinessException("Raw material already associated with this product");
        }

        prm.setProductId(productId);
        return productRawMaterialRepository.save(prm);
    }

    @Override
    @Transactional
    public ProductRawMaterial update(Long productId, Long id, ProductRawMaterial prm) {
        var existing = productRawMaterialRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ProductRawMaterial", id));

        if (!existing.getProductId().equals(productId)) {
            throw new BusinessException("ProductRawMaterial does not belong to the specified product");
        }

        prm.setId(id);
        prm.setProductId(productId);
        return productRawMaterialRepository.update(prm);
    }

    @Override
    @Transactional
    public void delete(Long productId, Long id) {
        var existing = productRawMaterialRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ProductRawMaterial", id));

        if (!existing.getProductId().equals(productId)) {
            throw new BusinessException("ProductRawMaterial does not belong to the specified product");
        }

        productRawMaterialRepository.deleteById(id);
    }
}
