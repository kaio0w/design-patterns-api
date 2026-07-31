package com.dio.deliveryapi.payment;

import com.dio.deliveryapi.order.entity.PaymentMethod;
import java.math.BigDecimal;

public interface PaymentStrategy {

    PaymentMethod getMethod();

    PaymentResult pay(BigDecimal amount);
}
