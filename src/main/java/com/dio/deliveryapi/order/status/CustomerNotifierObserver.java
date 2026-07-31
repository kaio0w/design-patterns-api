package com.dio.deliveryapi.order.status;

import com.dio.deliveryapi.notification.NotificationSender;
import com.dio.deliveryapi.notification.NotificationSenderFactory;
import com.dio.deliveryapi.order.entity.Order;
import org.springframework.stereotype.Component;

@Component
public class CustomerNotifierObserver implements OrderStatusObserver {

    private final NotificationSenderFactory notificationSenderFactory;

    public CustomerNotifierObserver(NotificationSenderFactory notificationSenderFactory) {
        this.notificationSenderFactory = notificationSenderFactory;
    }

    @Override
    public void onStatusChanged(Order order) {
        NotificationSender sender = notificationSenderFactory.createSender(
                order.getCustomer().getNotificationChannel());
        sender.send(order.getCustomer(),
                "Your order #" + order.getId() + " is now " + order.getStatus());
    }
}
