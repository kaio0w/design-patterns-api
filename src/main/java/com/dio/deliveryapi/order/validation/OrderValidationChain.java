package com.dio.deliveryapi.order.validation;

import com.dio.deliveryapi.order.entity.Order;
import org.springframework.stereotype.Component;

@Component
public class OrderValidationChain {

    private final OrderValidationHandler firstHandler;

    public OrderValidationChain(
            CustomerValidator customerValidator,
            ItemsAvailabilityValidator itemsAvailabilityValidator,
            DeliveryAddressValidator deliveryAddressValidator,
            PaymentMethodValidator paymentMethodValidator) {
        customerValidator
                .setNext(itemsAvailabilityValidator)
                .setNext(deliveryAddressValidator)
                .setNext(paymentMethodValidator);
        this.firstHandler = customerValidator;
    }

    public void validate(Order order) {
        firstHandler.validate(order);
    }
}
