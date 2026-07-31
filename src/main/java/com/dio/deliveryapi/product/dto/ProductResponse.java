package com.dio.deliveryapi.product.dto;

import com.dio.deliveryapi.product.Product;
import java.math.BigDecimal;

public record ProductResponse(Long id, String name, String category, BigDecimal basePrice) {

    public static ProductResponse from(Product product) {
        return new ProductResponse(product.getId(), product.getName(), product.getCategory(), product.getBasePrice());
    }
}
