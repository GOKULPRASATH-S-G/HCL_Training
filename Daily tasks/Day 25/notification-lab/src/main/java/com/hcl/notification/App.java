package com.hcl.notification;

import com.hcl.notification.service.NotificationService;
import com.hcl.notification.service.DefaultNotificationService;
import com.hcl.notification.scope.SingletonBean;
import com.hcl.notification.scope.PrototypeBean;

import org.springframework.context.annotation.AnnotationConfigApplicationContext;

public class App {

    public static void main(String[] args) {

        try (AnnotationConfigApplicationContext context =
                     new AnnotationConfigApplicationContext(AppConfig.class)) {

            System.out.println("\n=== Notification Testing ===");

            NotificationService smsService = context.getBean(NotificationService.class);

            smsService.send("Your appointment is confirmed.");

            DefaultNotificationService emailService = context.getBean(DefaultNotificationService.class);

            emailService.send("Welcome to our notification system.");

            System.out.println("\n=== Singleton Scope Testing ===");

            SingletonBean singleton1 = context.getBean(SingletonBean.class);
            SingletonBean singleton2 = context.getBean(SingletonBean.class);

            System.out.println("Singleton Object 1: "
                    + System.identityHashCode(singleton1));

            System.out.println("Singleton Object 2: "
                    + System.identityHashCode(singleton2));

            System.out.println("Same Singleton Object: "
                    + (singleton1 == singleton2));

            System.out.println("\n=== Prototype Scope Testing ===");

            PrototypeBean prototype1 = context.getBean(PrototypeBean.class);
            PrototypeBean prototype2 = context.getBean(PrototypeBean.class);

            System.out.println("Prototype Object 1: "
                    + System.identityHashCode(prototype1));

            System.out.println("Prototype Object 2: "
                    + System.identityHashCode(prototype2));

            System.out.println("Same Prototype Object: "
                    + (prototype1 == prototype2));
        }
    }

}
