package com.autoflex.adapter.in.rest.dto;

import com.autoflex.domain.model.RawMaterial;

import java.math.BigDecimal;

public class RawMaterialResponse {

    private Long id;
    private String name;
    private BigDecimal stockQuantity;

    public RawMaterialResponse() {
    }

    public RawMaterialResponse(Long id, String name, BigDecimal stockQuantity) {
        this.id = id;
        this.name = name;
        this.stockQuantity = stockQuantity;
    }

    public static RawMaterialResponse fromDomain(RawMaterial rawMaterial) {
        return new RawMaterialResponse(rawMaterial.getId(), rawMaterial.getName(), rawMaterial.getStockQuantity());
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public BigDecimal getStockQuantity() {
        return stockQuantity;
    }

    public void setStockQuantity(BigDecimal stockQuantity) {
        this.stockQuantity = stockQuantity;
    }
}
