package com.hcl.notification.sender;

import org.springframework.stereotype.Component;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;

@Component("smsSender")
public class SmsSender implements NotificationSender {

    public SmsSender() {
        System.out.println("SmsSender constructor called");
    }

    @PostConstruct
    public void init() {
        System.out.println("SmsSender initialized - PostConstruct");
    }

    @Override
    public void sendNotification(String message) {
        System.out.println("SMS Notification: " + message);
    }

    @PreDestroy
    public void destroy() {
        System.out.println("SmsSender destroyed - PreDestroy");
    }

}
