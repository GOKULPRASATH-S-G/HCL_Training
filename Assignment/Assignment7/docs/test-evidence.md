# Endpoint test evidence

Run `scripts/test-requests.sh` and paste the output below. Add screenshots (Postman or terminal) as well.

| # | Request | Expected | Actual | Pass? |
|---|---------|----------|--------|-------|
| 1 | `GET /api/public/health` (no token) | 200 | | |
| 2 | `GET /api/students` (no token) | 401 | | |
| 3 | `POST /api/auth/login`, `student1` + wrong password | 401 | | |
| 4 | `POST /api/auth/login`, `admin` / `Admin@123` | 200 + token | | |
| 5 | `GET /api/students` with STUDENT token | 200 | | |
| 6 | `DELETE /api/students/1` with STUDENT token | 403 | | |
| 7 | `DELETE /api/students/1` with ADMIN token | 204 (or 404) | | |
| 8 | `GET /api/students` with tampered token | 401 | | |
| 9 | Expired token (`expiration-ms=1000`, wait 2s) | 401 | | |

## Terminal output

```
(paste here)
```
