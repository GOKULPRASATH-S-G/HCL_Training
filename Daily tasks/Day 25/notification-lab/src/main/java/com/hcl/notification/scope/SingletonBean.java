package com.hcl.notification.scope;

import org.springframework.stereotype.Component;
import org.springframework.context.annotation.Scope;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;

@Component
@Scope(ConfigurableBeanFactory.SCOPE_SINGLETON)
public class SingletonBean {

    public SingletonBean() {
        System.out.println("SingletonBean constructor called");
    }

    @PostConstruct
    public void init() {
        System.out.println("SingletonBean initialized - PostConstruct");
    }

    @PreDestroy
    public void destroy() {
        System.out.println("SingletonBean destroyed - PreDestroy");
    }

}
