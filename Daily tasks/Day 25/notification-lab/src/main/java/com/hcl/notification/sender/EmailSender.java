package com.hcl.notification.sender;

import org.springframework.stereotype.Component;
import org.springframework.context.annotation.Primary;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;

@Component
@Primary
public class EmailSender implements NotificationSender {

    public EmailSender() {
        System.out.println("EmailSender constructor called");
    }

    @PostConstruct
    public void init() {
        System.out.println("EmailSender initialized - PostConstruct");
    }

    @Override
    public void sendNotification(String message) {
        System.out.println("Email Notification: " + message);
    }

    @PreDestroy
    public void destroy() {
        System.out.println("EmailSender destroyed - PreDestroy");
    }

}
