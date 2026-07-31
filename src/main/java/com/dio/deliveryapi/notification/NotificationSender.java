package com.dio.deliveryapi.notification;

import com.dio.deliveryapi.customer.Customer;

public interface NotificationSender {

    void send(Customer customer, String message);
}
