package com.autoflex.domain.port.in;

import com.autoflex.domain.model.RawMaterial;

import java.util.List;

public interface RawMaterialUseCase {

    List<RawMaterial> findAll();

    RawMaterial findById(Long id);

    RawMaterial create(RawMaterial rawMaterial);

    RawMaterial update(Long id, RawMaterial rawMaterial);

    void delete(Long id);
}
