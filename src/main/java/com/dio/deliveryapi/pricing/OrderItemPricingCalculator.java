package com.dio.deliveryapi.pricing;

import com.dio.deliveryapi.order.entity.OrderItem;
import com.dio.deliveryapi.order.entity.OrderItemExtra;
import java.math.BigDecimal;
import org.springframework.stereotype.Component;

@Component
public class OrderItemPricingCalculator {

    public BigDecimal calculateUnitPrice(OrderItem item) {
        Priceable price = new BaseItemPrice(item.getProduct().getBasePrice());
        for (OrderItemExtra extra : item.getExtras()) {
            price = new ToppingDecorator(price, extra.getPrice());
        }
        return price.getPrice();
    }

    public BigDecimal calculateLineTotal(OrderItem item) {
        return calculateUnitPrice(item).multiply(BigDecimal.valueOf(item.getQuantity()));
    }
}
