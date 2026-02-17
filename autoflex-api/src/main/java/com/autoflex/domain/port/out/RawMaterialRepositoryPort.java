package com.autoflex.domain.port.out;

import com.autoflex.domain.model.RawMaterial;

import java.util.List;
import java.util.Optional;

public interface RawMaterialRepositoryPort {

    List<RawMaterial> findAll();

    Optional<RawMaterial> findById(Long id);

    RawMaterial save(RawMaterial rawMaterial);

    RawMaterial update(RawMaterial rawMaterial);

    void deleteById(Long id);

    boolean existsById(Long id);
}
