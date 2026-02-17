package com.autoflex.application.service;

import com.autoflex.domain.model.*;
import com.autoflex.domain.port.in.ProductionSuggestionUseCase;
import com.autoflex.domain.port.out.ProductRawMaterialRepositoryPort;
import com.autoflex.domain.port.out.ProductRepositoryPort;
import com.autoflex.domain.port.out.RawMaterialRepositoryPort;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

@ApplicationScoped
public class ProductionSuggestionService implements ProductionSuggestionUseCase {

    @Inject
    ProductRepositoryPort productRepository;

    @Inject
    RawMaterialRepositoryPort rawMaterialRepository;

    @Inject
    ProductRawMaterialRepositoryPort productRawMaterialRepository;

    @Override
    public ProductionSuggestion calculateSuggestion() {
        // 1. Load all products sorted by value DESC (greedy: prioritize highest value)
        List<Product> products = productRepository.findAll().stream()
                .sorted(Comparator.comparing(Product::getValue).reversed())
                .toList();

        // 2. Build a snapshot of available stock (mutable copy)
        Map<Long, BigDecimal> availableStock = rawMaterialRepository.findAll().stream()
                .collect(Collectors.toMap(
                        RawMaterial::getId,
                        RawMaterial::getStockQuantity,
                        (a, b) -> a,
                        HashMap::new
                ));

        // 3. Pre-load all compositions grouped by product
        List<ProductRawMaterial> allCompositions = productRawMaterialRepository.findAll();
        Map<Long, List<ProductRawMaterial>> compositionByProduct = allCompositions.stream()
                .collect(Collectors.groupingBy(ProductRawMaterial::getProductId));

        // 4. Greedy algorithm: for each product (highest value first)
        List<ProductionSuggestionItem> suggestions = new ArrayList<>();

        for (Product product : products) {
            List<ProductRawMaterial> composition = compositionByProduct
                    .getOrDefault(product.getId(), Collections.emptyList());

            if (composition.isEmpty()) {
                continue;
            }

            // Calculate maximum producible quantity
            long maxQuantity = Long.MAX_VALUE;
            for (ProductRawMaterial prm : composition) {
                BigDecimal available = availableStock.getOrDefault(prm.getRawMaterialId(), BigDecimal.ZERO);
                long possible = available.divide(prm.getQuantityNeeded(), 0, RoundingMode.FLOOR).longValue();
                maxQuantity = Math.min(maxQuantity, possible);
            }

            if (maxQuantity > 0 && maxQuantity != Long.MAX_VALUE) {
                // Reserve raw materials from available stock
                for (ProductRawMaterial prm : composition) {
                    BigDecimal consumed = prm.getQuantityNeeded()
                            .multiply(BigDecimal.valueOf(maxQuantity));
                    availableStock.merge(prm.getRawMaterialId(), consumed, BigDecimal::subtract);
                }

                BigDecimal totalValue = product.getValue()
                        .multiply(BigDecimal.valueOf(maxQuantity));

                suggestions.add(new ProductionSuggestionItem(product, maxQuantity, totalValue));
            }
        }

        // 5. Calculate grand total
        BigDecimal grandTotal = suggestions.stream()
                .map(ProductionSuggestionItem::getTotalValue)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new ProductionSuggestion(suggestions, grandTotal);
    }
}
