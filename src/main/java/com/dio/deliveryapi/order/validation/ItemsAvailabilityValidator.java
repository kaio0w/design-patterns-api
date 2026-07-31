package com.dio.deliveryapi.order.validation;

import com.dio.deliveryapi.exception.OrderValidationException;
import com.dio.deliveryapi.order.entity.Order;
import com.dio.deliveryapi.order.entity.OrderItem;
import org.springframework.stereotype.Component;

@Component
public class ItemsAvailabilityValidator extends OrderValidationHandler {

    @Override
    protected void doValidate(Order order) {
        if (order.getItems() == null || order.getItems().isEmpty()) {
            throw new OrderValidationException("Order must have at least one item");
        }
        for (OrderItem item : order.getItems()) {
            if (item.getProduct() == null) {
                throw new OrderValidationException("Order item is missing a product");
            }
            if (item.getQuantity() <= 0) {
                throw new OrderValidationException("Order item quantity must be greater than zero: " + item.getProduct().getName());
            }
        }
    }
}
