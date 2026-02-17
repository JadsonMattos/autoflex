package com.autoflex.application.service;

import com.autoflex.domain.exception.ResourceNotFoundException;
import com.autoflex.domain.model.RawMaterial;
import com.autoflex.domain.port.in.RawMaterialUseCase;
import com.autoflex.domain.port.out.RawMaterialRepositoryPort;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.util.List;

@ApplicationScoped
public class RawMaterialService implements RawMaterialUseCase {

    @Inject
    RawMaterialRepositoryPort rawMaterialRepository;

    @Override
    public List<RawMaterial> findAll() {
        return rawMaterialRepository.findAll();
    }

    @Override
    public RawMaterial findById(Long id) {
        return rawMaterialRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("RawMaterial", id));
    }

    @Override
    @Transactional
    public RawMaterial create(RawMaterial rawMaterial) {
        return rawMaterialRepository.save(rawMaterial);
    }

    @Override
    @Transactional
    public RawMaterial update(Long id, RawMaterial rawMaterial) {
        if (!rawMaterialRepository.existsById(id)) {
            throw new ResourceNotFoundException("RawMaterial", id);
        }
        rawMaterial.setId(id);
        return rawMaterialRepository.update(rawMaterial);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!rawMaterialRepository.existsById(id)) {
            throw new ResourceNotFoundException("RawMaterial", id);
        }
        rawMaterialRepository.deleteById(id);
    }
}
