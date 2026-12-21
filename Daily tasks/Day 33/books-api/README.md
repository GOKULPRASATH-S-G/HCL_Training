# Day 33 – Spring Data JPA Part 2

## Overview
Day 33 focuses on advanced Spring Data JPA concepts, including entity relationships, pagination, sorting, transaction management, and optimistic locking.

## Topics Covered

### 1. Entity Relationships
- `@OneToMany`
- `@ManyToOne`
- `@ManyToMany`
- Owning side of relationships
- Cascade types
- Fetch types: LAZY and EAGER

### 2. N+1 Query Problem
The N+1 problem occurs when an application executes one query to retrieve a list of records and additional queries to retrieve related data for each record.

**Solution:** Use fetch joins to retrieve related entities efficiently and reduce unnecessary database queries.

### 3. Pagination and Sorting
- `Pageable` – Defines pagination information.
- `Page` – Contains the requested page of results and pagination metadata.
- `Sort` – Sorts records based on selected fields.
- Helps retrieve large amounts of data in manageable portions.

### 4. Transaction Management
`@Transactional` manages database operations as a single transaction.

Important concepts:
- Transaction propagation
- Rollback rules
- Commit and rollback
- Data consistency

### 5. Optimistic Locking
Optimistic locking prevents conflicting updates when multiple users modify the same database record.

The `@Version` annotation maintains a version number for an entity. If another transaction updates the record first, a conflicting update can fail.

## Hands-on Tasks

### Books API
- Create Author and Book entity relationships.
- Implement paginated and sorted book listing.
- Fix an N+1 query problem using a fetch join.
- Implement a transactional borrow operation.
- Demonstrate transaction rollback when an operation fails.
- Demonstrate an optimistic locking conflict using `@Version`.


## Conclusion

Day 33 helped develop an understanding of advanced JPA operations, efficient database retrieval, entity relationships, transaction management, and concurrency control in Spring Boot applications.