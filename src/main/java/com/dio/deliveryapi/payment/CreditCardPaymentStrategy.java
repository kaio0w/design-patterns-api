package com.dio.deliveryapi.payment;

import com.dio.deliveryapi.order.entity.PaymentMethod;
import java.math.BigDecimal;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class CreditCardPaymentStrategy implements PaymentStrategy {

    @Override
    public PaymentMethod getMethod() {
        return PaymentMethod.CREDIT_CARD;
    }

    @Override
    public PaymentResult pay(BigDecimal amount) {
        String transactionId = "CC-" + UUID.randomUUID();
        return new PaymentResult(true, transactionId, "Credit card payment of " + amount + " approved");
    }
}
