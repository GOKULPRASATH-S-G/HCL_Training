# Error response samples (Day 30)

Every error from the Books API is a **ProblemDetail** (RFC 7807), sent as `Content-Type: application/problem+json`. Invalid input returns **400**. The API does not return **500** for client mistakes.

Run `bash scripts/capture-error-samples.sh` with the app running. It writes the exact responses from your machine to `samples/`. The examples below show the expected shape.

## Validation failure (400)

Request: `POST /api/v1/books` with `{"title":"","author":" ","isbn":"","year":0}`

```json
{
  "type": "about:blank",
  "title": "Validation failed",
  "status": 400,
  "detail": "One or more fields are invalid",
  "errors": [
    { "field": "title",  "message": "must not be blank", "rejectedValue": "" },
    { "field": "author", "message": "must not be blank", "rejectedValue": " " },
    { "field": "isbn",   "message": "must not be blank", "rejectedValue": "" },
    { "field": "year",   "message": "must be greater than 0", "rejectedValue": 0 }
  ]
}
```

## Custom @ValidIsbn failure (400)

Request: `POST /api/v1/books` with `"isbn": "9780134757590"` (wrong checksum)

```json
{
  "type": "about:blank",
  "title": "Validation failed",
  "status": 400,
  "detail": "One or more fields are invalid",
  "errors": [
    { "field": "isbn", "message": "must be a valid ISBN-10 or ISBN-13", "rejectedValue": "9780134757590" }
  ]
}
```

## Not found (404)

Request: `GET /api/v1/books/9999`

```json
{
  "type": "about:blank",
  "title": "Book not found",
  "status": 404,
  "detail": "Book with id 9999 was not found"
}
```

