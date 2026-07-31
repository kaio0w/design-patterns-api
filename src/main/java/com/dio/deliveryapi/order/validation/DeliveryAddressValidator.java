package com.dio.deliveryapi.order.validation;

import com.dio.deliveryapi.exception.OrderValidationException;
import com.dio.deliveryapi.order.entity.Order;
import org.springframework.stereotype.Component;

@Component
public class DeliveryAddressValidator extends OrderValidationHandler {

    @Override
    protected void doValidate(Order order) {
        if (order.getDeliveryAddress() == null || order.getDeliveryAddress().isBlank()) {
            throw new OrderValidationException("Order must have a delivery address");
        }
    }
}
