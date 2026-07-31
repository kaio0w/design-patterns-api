package com.dio.deliveryapi.pricing;

import static org.assertj.core.api.Assertions.assertThat;

import com.dio.deliveryapi.order.entity.OrderItem;
import com.dio.deliveryapi.order.entity.OrderItemExtra;
import com.dio.deliveryapi.product.Product;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

class PricingDecoratorTest {

    private final OrderItemPricingCalculator calculator = new OrderItemPricingCalculator();

    @Test
    void baseItemWithNoExtrasKeepsBasePrice() {
        Product product = new Product();
        product.setBasePrice(new BigDecimal("30.00"));
        OrderItem item = new OrderItem(product, 1, List.of());

        assertThat(calculator.calculateUnitPrice(item)).isEqualByComparingTo("30.00");
    }

    @Test
    void eachToppingDecoratorAddsItsOwnPriceOnTop() {
        Product product = new Product();
        product.setBasePrice(new BigDecimal("30.00"));
        List<OrderItemExtra> extras = List.of(
                new OrderItemExtra("Extra cheese", new BigDecimal("5.00")),
                new OrderItemExtra("Bacon", new BigDecimal("7.50")));
        OrderItem item = new OrderItem(product, 1, extras);

        assertThat(calculator.calculateUnitPrice(item)).isEqualByComparingTo("42.50");
    }

    @Test
    void lineTotalMultipliesDecoratedUnitPriceByQuantity() {
        Product product = new Product();
        product.setBasePrice(new BigDecimal("10.00"));
        List<OrderItemExtra> extras = List.of(new OrderItemExtra("Extra sauce", new BigDecimal("2.00")));
        OrderItem item = new OrderItem(product, 3, extras);

        assertThat(calculator.calculateLineTotal(item)).isEqualByComparingTo("36.00");
    }
}
