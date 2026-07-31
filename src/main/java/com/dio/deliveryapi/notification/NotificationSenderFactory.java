package com.dio.deliveryapi.notification;

import org.springframework.stereotype.Component;

@Component
public class NotificationSenderFactory {

    public NotificationSender createSender(NotificationChannel channel) {
        return switch (channel) {
            case EMAIL -> new EmailNotificationSender();
            case SMS -> new SmsNotificationSender();
        };
    }
}
