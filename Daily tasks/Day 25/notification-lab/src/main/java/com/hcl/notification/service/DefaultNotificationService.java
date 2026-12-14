package com.hcl.notification.service;

import com.hcl.notification.sender.NotificationSender;
import org.springframework.stereotype.Service;

@Service
public class DefaultNotificationService {

    private final NotificationSender notificationSender;

    public DefaultNotificationService(NotificationSender notificationSender) {
        this.notificationSender = notificationSender;
    }

    public void send(String message) {
        notificationSender.sendNotification(message);
    }

}
