package com.hcl.notification.service;

import com.hcl.notification.sender.NotificationSender;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {

    private final NotificationSender notificationSender;

    public NotificationService(
            @Qualifier("smsSender") NotificationSender notificationSender) {
        this.notificationSender = notificationSender;
    }

    public void send(String message) {
        notificationSender.sendNotification(message);
    }

}
