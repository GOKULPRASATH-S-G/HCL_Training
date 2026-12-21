#!/usr/bin/env bash
# Checks that data survives a restart of the app.
#
#   1. bash scripts/verify-persistence.sh save    creates a book and records its id
#   2. Stop the app (Ctrl+C) and start it again:  mvn spring-boot:run
#   3. bash scripts/verify-persistence.sh check   the book should still be there
set -u
BASE="${BASE:-http://localhost:8080}"
ID_FILE=".persistence-check-id"
BODY='{"title":"Persistence Check","author":"Day 32 Tester","isbn":"9780306406157","year":2026}'

case "${1:-}" in
  save)
    resp=$(curl -s -w '\n%{http_code}' -X POST -H "Content-Type: application/json" -d "$BODY" "$BASE/api/v1/books")
    code=$(echo "$resp" | tail -1)
    json=$(echo "$resp" | sed '$d')
    if [ "$code" != "201" ]; then
      echo "Expected 201 but got $code. Response: $json"
      echo "If it is 409, this book was already saved by an earlier run. Run 'check' instead."
      exit 1
    fi
    echo "$json" | python3 -c 'import json,sys; print(json.load(sys.stdin)["id"])' > "$ID_FILE"
    echo "Saved book id $(cat "$ID_FILE"). Now stop the app, start it again, and run: bash scripts/verify-persistence.sh check"
    ;;
  check)
    if [ ! -f "$ID_FILE" ]; then echo "No saved id found. Run 'save' first."; exit 1; fi
    id=$(cat "$ID_FILE")
    code=$(curl -s -o /dev/null -w '%{http_code}' "$BASE/api/v1/books/$id")
    if [ "$code" = "200" ]; then
      echo "PASS: book $id survived the restart."
    else
      echo "FAIL: book $id returned $code after the restart. Is the app running, and is MySQL up?"
      exit 1
    fi
    ;;
  *)
    echo "Usage: bash scripts/verify-persistence.sh save|check"
    exit 1
    ;;
esac
