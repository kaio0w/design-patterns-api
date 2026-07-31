package com.dio.deliveryapi.order;

import com.dio.deliveryapi.order.entity.Order;
import com.dio.deliveryapi.payment.PaymentResult;

public record OrderPaymentOutcome(Order order, PaymentResult paymentResult) {
}
