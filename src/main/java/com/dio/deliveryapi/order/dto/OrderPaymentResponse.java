package com.dio.deliveryapi.order.dto;

import com.dio.deliveryapi.order.OrderPaymentOutcome;
import com.dio.deliveryapi.payment.PaymentResult;

public record OrderPaymentResponse(OrderResponse order, PaymentResult payment) {

    public static OrderPaymentResponse from(OrderPaymentOutcome outcome) {
        return new OrderPaymentResponse(OrderResponse.from(outcome.order()), outcome.paymentResult());
    }
}
