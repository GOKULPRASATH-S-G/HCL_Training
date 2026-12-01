# Day 14 – Streams API: Sales Analytics

## Objective
Develop a Java application using the Stream API to analyse 1,000 sample sales orders.

## Concepts Covered
- Stream creation using `IntStream`
- Intermediate operations: `filter()`, `map()`, `flatMap()`, `sorted()`, `distinct()`, `limit()`
- Terminal operations: `reduce()`, `collect()`, `count()`, `anyMatch()`
- Collectors API: `groupingBy()`, `partitioningBy()`, `summingDouble()`, `joining()`
- Average calculations using `average()`
- Sequential and parallel streams

## Features
1. Calculate revenue by category.
2. Identify the top three customers by spending.
3. Partition orders into completed and non-completed groups.
4. Calculate average basket size.
5. Generate a unique comma-separated product list.
6. Calculate total revenue and order count.
7. Compare sequential and parallel stream execution time.

## Technologies
- Java 21
- Maven
- Java Stream API
