# Day 28 – RESTful API Development (Part 1)

## Overview

This project demonstrates the development of a RESTful API using Spring Boot. A Books API is implemented to perform CRUD operations, search books using query parameters, and handle HTTP responses using `ResponseEntity`.

The application uses in-memory storage to manage book details without requiring a database.


## Features Implemented

- Retrieve all books.
- Retrieve a book using its ID.
- Add a new book.
- Update existing book details.
- Delete a book.
- Search books by title.
- Generate unique IDs for books.
- Validate incoming book details.
- Handle missing book IDs using exception handling.
- Return appropriate HTTP status codes.
- Include a Location header when creating a new book.

## REST API Endpoints

Base URL: `http://localhost:8080/api/v1/books`

| HTTP Method | Endpoint | Description |
|---|---|---|
| GET | `/api/v1/books` | Retrieve all books |
| GET | `/api/v1/books/{id}` | Retrieve a book by ID |
| POST | `/api/v1/books` | Create a new book |
| PUT | `/api/v1/books/{id}` | Update a book |
| DELETE | `/api/v1/books/{id}` | Delete a book |
| GET | `/api/v1/books/search?title=Java` | Search books by title |

## Key Concepts Covered

### 1. REST Controller

Used `@RestController` to handle HTTP requests and return API responses.

### 2. Request Mapping

Used annotations such as:
- `@RequestMapping`
- `@GetMapping`
- `@PostMapping`
- `@PutMapping`
- `@DeleteMapping`

### 3. Request Handling

- `@PathVariable` – Extracts values from URL paths.
- `@RequestParam` – Extracts query parameters.
- `@RequestBody` – Reads JSON data from request bodies.

### 4. Data Transfer Objects (DTOs)

Created separate request and response DTOs to transfer data between the client and server without directly exposing the model object.

### 5. Mapping Layer

Implemented a mapper to convert request DTOs into model objects and model objects into response DTOs.

### 6. ResponseEntity

Used `ResponseEntity` to control HTTP status codes, response bodies, and headers.

### 7. HTTP Status Codes

| Status Code | Description |
|---|---|
| 200 OK | Request completed successfully |
| 201 Created | New book created successfully |
| 204 No Content | Book deleted successfully |
| 400 Bad Request | Invalid request data |
| 404 Not Found | Requested book does not exist |


## Testing

The API endpoints are tested using Postman.

The testing covers:
- GET all books.
- GET book by ID.
- POST a new book.
- PUT book details.
- DELETE a book.
- Search books by title.
- Invalid requests and missing book IDs.

The Postman collection is maintained in the `postman` folder.

## Learning Outcome

Through this task, I gained practical experience in developing RESTful APIs using Spring Boot, handling HTTP requests, working with DTOs and mapping layers, managing HTTP responses, implementing CRUD operations, and testing APIs using Postman.