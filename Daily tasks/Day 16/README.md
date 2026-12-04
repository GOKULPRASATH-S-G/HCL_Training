# Day 16 – Concurrency Essentials: Price Aggregator

## Objective
Develop a Java application to fetch prices from three suppliers using different approaches and compare their execution times.

## Concepts Covered
- Threads and ExecutorService
- Runnable and Callable
- Future and Future.get()
- CompletableFuture and supplyAsync()
- thenApply(), thenCombine(), allOf()
- Exception handling using exceptionally()

## Features
1. Fetch prices sequentially from three suppliers.
2. Fetch prices using ExecutorService and Callable.
3. Use Future to retrieve supplier results.
4. Fetch prices asynchronously using CompletableFuture.
5. Handle supplier failure using exceptionally().
6. Compare sequential and asynchronous execution times.

## Technologies
- Java 21
- Maven
- Java Concurrency API