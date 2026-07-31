package com.dio.deliveryapi.pricing;

import java.math.BigDecimal;

public class ToppingDecorator implements Priceable {

    private final Priceable wrapped;
    private final BigDecimal toppingPrice;

    public ToppingDecorator(Priceable wrapped, BigDecimal toppingPrice) {
        this.wrapped = wrapped;
        this.toppingPrice = toppingPrice;
    }

    @Override
    public BigDecimal getPrice() {
        return wrapped.getPrice().add(toppingPrice);
    }
}
