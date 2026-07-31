package com.dio.deliveryapi.pricing;

import java.math.BigDecimal;

public class BaseItemPrice implements Priceable {

    private final BigDecimal basePrice;

    public BaseItemPrice(BigDecimal basePrice) {
        this.basePrice = basePrice;
    }

    @Override
    public BigDecimal getPrice() {
        return basePrice;
    }
}
