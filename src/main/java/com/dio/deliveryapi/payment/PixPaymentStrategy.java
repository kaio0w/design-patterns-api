package com.dio.deliveryapi.payment;

import com.dio.deliveryapi.order.entity.PaymentMethod;
import java.math.BigDecimal;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class PixPaymentStrategy implements PaymentStrategy {

    @Override
    public PaymentMethod getMethod() {
        return PaymentMethod.PIX;
    }

    @Override
    public PaymentResult pay(BigDecimal amount) {
        String transactionId = "PIX-" + UUID.randomUUID();
        return new PaymentResult(true, transactionId, "Pix payment of " + amount + " confirmed instantly");
    }
}
