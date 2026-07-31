package com.dio.deliveryapi.notification;

import com.dio.deliveryapi.customer.Customer;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class EmailNotificationSender implements NotificationSender {

    @Override
    public void send(Customer customer, String message) {
        log.info("[EMAIL to {}] {}", customer.getEmail(), message);
    }
}
