package com.dio.deliveryapi.payment;

import com.dio.deliveryapi.order.entity.PaymentMethod;
import java.math.BigDecimal;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class BoletoPaymentStrategy implements PaymentStrategy {

    @Override
    public PaymentMethod getMethod() {
        return PaymentMethod.BOLETO;
    }

    @Override
    public PaymentResult pay(BigDecimal amount) {
        String barcode = "BOL-" + UUID.randomUUID();
        return new PaymentResult(false, barcode, "Boleto of " + amount + " generated, awaiting compensation");
    }
}
