package com.autoflex.adapter.in.rest.dto;

import com.autoflex.domain.model.ProductRawMaterial;

import java.math.BigDecimal;

public class ProductRawMaterialResponse {

    private Long id;
    private Long productId;
    private Long rawMaterialId;
    private String rawMaterialName;
    private BigDecimal quantityNeeded;

    public ProductRawMaterialResponse() {
    }

    public static ProductRawMaterialResponse fromDomain(ProductRawMaterial domain) {
        ProductRawMaterialResponse response = new ProductRawMaterialResponse();
        response.setId(domain.getId());
        response.setProductId(domain.getProductId());
        response.setRawMaterialId(domain.getRawMaterialId());
        response.setRawMaterialName(domain.getRawMaterialName());
        response.setQuantityNeeded(domain.getQuantityNeeded());
        return response;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public Long getRawMaterialId() {
        return rawMaterialId;
    }

    public void setRawMaterialId(Long rawMaterialId) {
        this.rawMaterialId = rawMaterialId;
    }

    public String getRawMaterialName() {
        return rawMaterialName;
    }

    public void setRawMaterialName(String rawMaterialName) {
        this.rawMaterialName = rawMaterialName;
    }

    public BigDecimal getQuantityNeeded() {
        return quantityNeeded;
    }

    public void setQuantityNeeded(BigDecimal quantityNeeded) {
        this.quantityNeeded = quantityNeeded;
    }
}
