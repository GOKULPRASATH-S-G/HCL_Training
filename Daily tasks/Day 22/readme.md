# Day 22 – Transactions

## Objective
Understand and practise SQL transactions using PostgreSQL by performing bank transfers, handling failures, and managing concurrent database operations.

## Concepts Covered
- Transactions
- BEGIN, COMMIT and ROLLBACK
- ACID properties
- SAVEPOINT and ROLLBACK TO SAVEPOINT
- Transaction isolation levels
- READ COMMITTED
- Row-level locking
- SELECT FOR UPDATE
- Two-session concurrency

## Features
1. Create a bank accounts table.
2. Perform money transfers using transactions.
3. Commit successful transactions.
4. Roll back failed transactions.
5. Use savepoints to roll back partial changes.
6. Demonstrate concurrent updates using two database sessions.
7. Practise row-level locking using SELECT FOR UPDATE.
8. Verify transaction results using SQL queries.

## Technologies
- PostgreSQL 16
- pgAdmin 4
- SQL

## Project Files
- `transactions.sql` – SQL scripts for transaction operations.
- `screenshots/` – Screenshots demonstrating COMMIT, ROLLBACK and two-session concurrency.
