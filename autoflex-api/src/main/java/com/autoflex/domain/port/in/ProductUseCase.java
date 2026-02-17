package com.autoflex.domain.port.in;

import com.autoflex.domain.model.Product;

import java.util.List;

public interface ProductUseCase {

    List<Product> findAll();

    Product findById(Long id);

    Product create(Product product);

    Product update(Long id, Product product);

    void delete(Long id);
}
