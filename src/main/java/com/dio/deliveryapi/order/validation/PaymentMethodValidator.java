package com.dio.deliveryapi.order.validation;

import com.dio.deliveryapi.exception.OrderValidationException;
import com.dio.deliveryapi.order.entity.Order;
import org.springframework.stereotype.Component;

@Component
public class PaymentMethodValidator extends OrderValidationHandler {

    @Override
    protected void doValidate(Order order) {
        if (order.getPaymentMethod() == null) {
            throw new OrderValidationException("Order must specify a payment method");
        }
    }
}
