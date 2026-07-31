package com.dio.deliveryapi.payment;

public record PaymentResult(boolean approved, String transactionId, String message) {
}
