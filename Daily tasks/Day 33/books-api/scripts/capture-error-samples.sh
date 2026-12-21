#!/usr/bin/env bash
# Saves the REAL error responses from the running app into samples/, one file per case.
# Start the app first (mvn spring-boot:run), then run from the project folder:
#   bash scripts/capture-error-samples.sh
set -u
BASE="${BASE:-http://localhost:8080}"
OUT="samples"
mkdir -p "$OUT"

# capture <file-name> <curl options and URL path...>
# Saves the full response (status line, headers, body) and prints the status line.
capture() {
  local name="$1"; shift
  curl -s -i "$@" > "$OUT/$name.http"
  printf "%-45s %s\n" "$name" "$(head -1 "$OUT/$name.http" | tr -d '\r')"
}

JSON='Content-Type: application/json'

capture 01-validation-all-fields-invalid   -X POST -H "$JSON" -d '{"title":"","author":"","isbn":"123","year":0}' "$BASE/api/v1/books"
capture 02-validation-bad-isbn-checksum    -X POST -H "$JSON" -d '{"title":"Refactoring","author":"Martin Fowler","isbn":"9780134757590","year":2018}' "$BASE/api/v1/books"
capture 03-validation-year-too-large       -X POST -H "$JSON" -d '{"title":"Future Book","author":"Someone","isbn":"9780134757599","year":3000}' "$BASE/api/v1/books"
capture 04-patch-blank-title               -X PATCH -H "$JSON" -d '{"title":"   "}' "$BASE/api/v1/books/1"
capture 05-patch-invalid-isbn              -X PATCH -H "$JSON" -d '{"isbn":"abc"}' "$BASE/api/v1/books/1"
capture 06-malformed-json                  -X POST -H "$JSON" -d '{"title": "Broken"' "$BASE/api/v1/books"
capture 07-wrong-content-type              -X POST -H "Content-Type: text/plain" -d 'hello' "$BASE/api/v1/books"
capture 08-type-mismatch-year              "$BASE/api/v1/books?year=abc"
capture 09-type-mismatch-path-id           "$BASE/api/v1/books/abc"
capture 10-book-not-found                  "$BASE/api/v1/books/9999"
capture 11-author-not-found                "$BASE/api/v1/authors/9999"
capture 12-not-acceptable-csv              -H "Accept: text/csv" "$BASE/api/v1/books/1"
capture 13-method-not-allowed              -X PUT "$BASE/api/v1/authors/1"
capture 14-unknown-endpoint                "$BASE/api/v1/unknown"

echo
echo "Saved to $OUT/. Each file is the full raw response."
