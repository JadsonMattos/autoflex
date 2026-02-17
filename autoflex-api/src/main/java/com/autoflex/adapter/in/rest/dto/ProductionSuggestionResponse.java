package com.autoflex.adapter.in.rest.dto;

import com.autoflex.domain.model.ProductionSuggestion;
import com.autoflex.domain.model.ProductionSuggestionItem;

import java.math.BigDecimal;
import java.util.List;

public class ProductionSuggestionResponse {

    private List<SuggestionItemResponse> items;
    private BigDecimal grandTotal;

    public ProductionSuggestionResponse() {
    }

    public static ProductionSuggestionResponse fromDomain(ProductionSuggestion suggestion) {
        ProductionSuggestionResponse response = new ProductionSuggestionResponse();
        response.setGrandTotal(suggestion.getGrandTotal());
        response.setItems(suggestion.getItems().stream()
                .map(SuggestionItemResponse::fromDomain)
                .toList());
        return response;
    }

    public List<SuggestionItemResponse> getItems() {
        return items;
    }

    public void setItems(List<SuggestionItemResponse> items) {
        this.items = items;
    }

    public BigDecimal getGrandTotal() {
        return grandTotal;
    }

    public void setGrandTotal(BigDecimal grandTotal) {
        this.grandTotal = grandTotal;
    }

    public static class SuggestionItemResponse {
        private Long productId;
        private String productName;
        private BigDecimal productValue;
        private long quantity;
        private BigDecimal totalValue;

        public static SuggestionItemResponse fromDomain(ProductionSuggestionItem item) {
            SuggestionItemResponse response = new SuggestionItemResponse();
            response.setProductId(item.getProduct().getId());
            response.setProductName(item.getProduct().getName());
            response.setProductValue(item.getProduct().getValue());
            response.setQuantity(item.getQuantity());
            response.setTotalValue(item.getTotalValue());
            return response;
        }

        public Long getProductId() {
            return productId;
        }

        public void setProductId(Long productId) {
            this.productId = productId;
        }

        public String getProductName() {
            return productName;
        }

        public void setProductName(String productName) {
            this.productName = productName;
        }

        public BigDecimal getProductValue() {
            return productValue;
        }

        public void setProductValue(BigDecimal productValue) {
            this.productValue = productValue;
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
}
