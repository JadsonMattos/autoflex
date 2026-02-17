package com.autoflex.domain.model;

import java.math.BigDecimal;

public class ProductionSuggestionItem {

    private Product product;
    private long quantity;
    private BigDecimal totalValue;

    public ProductionSuggestionItem() {
    }

    public ProductionSuggestionItem(Product product, long quantity, BigDecimal totalValue) {
        this.product = product;
        this.quantity = quantity;
        this.totalValue = totalValue;
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public long getQuantity() {
        return quantity;
    }

    public void setQuantity(long quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getTotalValue() {
        return totalValue;
    }

    public void setTotalValue(BigDecimal totalValue) {
        this.totalValue = totalValue;
    }
}
