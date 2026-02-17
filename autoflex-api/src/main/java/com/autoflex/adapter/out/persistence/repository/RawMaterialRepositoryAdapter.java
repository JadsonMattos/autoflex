package com.autoflex.adapter.out.persistence.repository;

import com.autoflex.adapter.out.persistence.mapper.RawMaterialMapper;
import com.autoflex.adapter.out.persistence.repository.panache.RawMaterialPanacheRepository;
import com.autoflex.domain.exception.ResourceNotFoundException;
import com.autoflex.domain.model.RawMaterial;
import com.autoflex.domain.port.out.RawMaterialRepositoryPort;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class RawMaterialRepositoryAdapter implements RawMaterialRepositoryPort {

    @Inject
    RawMaterialPanacheRepository panacheRepo;

    @Inject
    RawMaterialMapper mapper;

    @Override
    public List<RawMaterial> findAll() {
        return panacheRepo.listAll().stream().map(mapper::toDomain).toList();
    }

    @Override
    public Optional<RawMaterial> findById(Long id) {
        return panacheRepo.find("id", id).firstResultOptional().map(mapper::toDomain);
    }

    @Override
    @Transactional
    public RawMaterial save(RawMaterial rawMaterial) {
        var entity = mapper.toEntity(rawMaterial);
        panacheRepo.persist(entity);
        return mapper.toDomain(entity);
    }

    @Override
    @Transactional
    public RawMaterial update(RawMaterial rawMaterial) {
        var entity = panacheRepo.find("id", rawMaterial.getId()).firstResult();
        if (entity == null) {
            throw new ResourceNotFoundException("RawMaterial", rawMaterial.getId());
        }
        mapper.updateEntity(entity, rawMaterial);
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
