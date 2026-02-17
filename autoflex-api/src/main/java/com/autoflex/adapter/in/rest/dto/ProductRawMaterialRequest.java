package com.autoflex.adapter.in.rest.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public class ProductRawMaterialRequest {

    @NotNull(message = "Raw material ID is required")
    private Long rawMaterialId;

    @NotNull(message = "Quantity needed is required")
    @Positive(message = "Quantity needed must be positive")
    private BigDecimal quantityNeeded;

    public ProductRawMaterialRequest() {
    }

    public ProductRawMaterialRequest(Long rawMaterialId, BigDecimal quantityNeeded) {
        this.rawMaterialId = rawMaterialId;
        this.quantityNeeded = quantityNeeded;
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
}
