# Day 25 – Spring Core Concepts: Notification Lab

## Objective

To understand Spring Core concepts by developing a simple Notification Lab application using the Spring Framework. The project demonstrates Inversion of Control (IoC), Dependency Injection (DI), Spring Beans, bean scopes, and bean lifecycle management.

## Concepts Covered

- Inversion of Control (IoC)
- Dependency Injection (DI)
- Constructor Injection
- Spring IoC Container and ApplicationContext
- `@Component` and `@Service`
- `@Configuration` and `@ComponentScan`
- `@Primary` and `@Qualifier`
- Singleton and Prototype Bean Scopes
- `@PostConstruct` and `@PreDestroy`

## Features

- Email and SMS notification implementations using a common interface.
- Constructor-based dependency injection.
- Email selection using `@Primary`.
- SMS selection using `@Qualifier`.
- Singleton scope demonstration.
- Prototype scope demonstration.
- Bean initialization and destruction lifecycle demonstration.

## Technologies

- Java 21
- Spring Framework 6.2.8
- Maven 3.9.9
- Jakarta Annotation API 2.1.1
- Antigravity IDE

## Execution Results

The application was successfully compiled and executed using Maven.

### Notification Testing

- SMS notification was successfully sent using `@Qualifier`.
- Email notification was successfully sent using `@Primary`.

### Singleton Scope Testing

- Both object references returned the same instance.
- Result: `Same Singleton Object: true`

### Prototype Scope Testing

- Two separate instances were created.
- Result: `Same Prototype Object: false`

### Bean Lifecycle Testing

- `@PostConstruct` executed during bean initialization.
- `@PreDestroy` executed when the Spring container was closed for managed singleton beans.

## Final Result

Successfully developed and executed the Notification Lab application, demonstrating Spring Core concepts, constructor injection, bean scopes, and bean lifecycle management.
