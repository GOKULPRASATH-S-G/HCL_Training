# Books API (Days 28-29: RESTful API Development)

A Spring Boot REST API for books and authors, stored in memory.

## Run it

Requirements: JDK 21, Maven 3.9+

```bash
mvn spring-boot:run
```

The API runs on http://localhost:8080. Data lives only while the app runs; restarting resets it to the seeded data.

## Endpoints

### Books

| Verb   | URL                    | Purpose                                                       | Success | Errors    |
|--------|------------------------|---------------------------------------------------------------|---------|-----------|
| GET    | /api/v1/books          | List or search (`?title=`, `?author=`, `?year=`)              | 200     | 406       |
| GET    | /api/v1/books/{id}     | Get one book                                                  | 200     | 404, 406  |
| POST   | /api/v1/books          | Create a book; response has a `Location` header               | 201     | -         |
| PUT    | /api/v1/books/{id}     | Replace a book (every field sent)                             | 200     | 404       |
| PATCH  | /api/v1/books/{id}     | Partial update (only the fields sent change)                  | 200     | 404       |
| DELETE | /api/v1/books/{id}     | Delete a book                                                 | 204     | 404       |

### Authors

| Verb | URL                          | Purpose                    | Success | Errors |
|------|------------------------------|----------------------------|---------|--------|
| GET  | /api/v1/authors              | List authors               | 200     | 406    |
| GET  | /api/v1/authors/{id}         | Get one author             | 200     | 404    |
| GET  | /api/v1/authors/{id}/books   | Nested: books by an author | 200     | 404    |

## Content negotiation

Send an `Accept` header to choose the response format:

- `Accept: application/json` gives JSON. This is the default when no Accept header is sent.
- `Accept: application/xml` gives XML.
- Any other type (for example `text/csv`) gets `406 Not Acceptable`.

## Partial update (PATCH)

PATCH takes a body with any subset of `title`, `author`, `isbn`, `year`. Fields you leave out keep their current value. An empty body `{}` changes nothing. PUT is different: it replaces every field, so a missing field is reset.

## Example requests

```bash
# JSON (default)
curl -i http://localhost:8080/api/v1/books/1

# XML
curl -i -H "Accept: application/xml" http://localhost:8080/api/v1/books/1

# unsupported format: expect 406
curl -i -H "Accept: text/csv" http://localhost:8080/api/v1/books/1

# partial update: only the year changes
curl -i -X PATCH http://localhost:8080/api/v1/books/1 \
  -H "Content-Type: application/json" -d '{"year":2024}'

# nested: books by author 1 (Robert C. Martin)
curl -i http://localhost:8080/api/v1/authors/1/books
```

## Test with Postman

1. Start the app.
2. Import `postman/Books-API.postman_collection.json` into Postman.
3. Click **Run collection** and run in order.
4. Every request has tests for its status code, headers and body. All should pass.

The collection stores the created book's id in `bookId` and the author's id in `authorId`, so later requests use them.

## Project layout

```
src/main/java/com/training/booksapi/
├── BooksApiApplication.java
├── controller/BookController.java      books: verbs, status codes, Location, PATCH
├── controller/AuthorController.java    authors and the nested /authors/{id}/books
├── dto/                                request and response records (JSON and XML shapes)
├── mapper/                             converts between DTOs and entities
├── model/Book.java, Author.java        entities (internal, never returned directly)
├── service/BookService.java            in-memory books, search, nested lookup
├── service/AuthorService.java          in-memory authors (added automatically on save)
└── exception/                          not-found exceptions, mapped to 404
```

## Notes for the Day 29 checklist

- PATCH is partial: null fields are left unchanged. PUT replaces everything.
- Content negotiation works from the Accept header. Unknown formats return 406.
- The nested route returns 404 when the author does not exist, and 200 with an empty array when the author has no books.
- Not covered yet, by design: global validation and error handling (Day 30), and database persistence with real foreign keys (Days 32 onward).
