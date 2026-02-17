package com.autoflex.domain.model;

import java.math.BigDecimal;
import java.util.List;

public class ProductionSuggestion {

    private List<ProductionSuggestionItem> items;
    private BigDecimal grandTotal;

    public ProductionSuggestion() {
    }

    public ProductionSuggestion(List<ProductionSuggestionItem> items, BigDecimal grandTotal) {
        this.items = items;
        this.grandTotal = grandTotal;
    }

    public List<ProductionSuggestionItem> getItems() {
        return items;
    }

    public void setItems(List<ProductionSuggestionItem> items) {
        this.items = items;
    }

    public BigDecimal getGrandTotal() {
        return grandTotal;
    }

    public void setGrandTotal(BigDecimal grandTotal) {
        this.grandTotal = grandTotal;
    }
}
