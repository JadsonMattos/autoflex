package com.autoflex.domain.model;

import java.math.BigDecimal;

public class ProductRawMaterial {

    private Long id;
    private Long productId;
    private Long rawMaterialId;
    private BigDecimal quantityNeeded;

    // Transient fields for convenience
    private String rawMaterialName;

    public ProductRawMaterial() {
    }

    public ProductRawMaterial(Long id, Long productId, Long rawMaterialId, BigDecimal quantityNeeded) {
        this.id = id;
        this.productId = productId;
        this.rawMaterialId = rawMaterialId;
        this.quantityNeeded = quantityNeeded;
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

    public BigDecimal getQuantityNeeded() {
        return quantityNeeded;
    }

    public void setQuantityNeeded(BigDecimal quantityNeeded) {
        this.quantityNeeded = quantityNeeded;
    }

    public String getRawMaterialName() {
        return rawMaterialName;
    }

    public void setRawMaterialName(String rawMaterialName) {
        this.rawMaterialName = rawMaterialName;
    }
}
