package com.dio.deliveryapi.order.validation;

import com.dio.deliveryapi.exception.OrderValidationException;
import com.dio.deliveryapi.order.entity.Order;
import org.springframework.stereotype.Component;

@Component
public class CustomerValidator extends OrderValidationHandler {

    @Override
    protected void doValidate(Order order) {
        if (order.getCustomer() == null) {
            throw new OrderValidationException("Order must have a customer");
        }
    }
}
