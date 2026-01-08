# Expense Tracker

A minimal full-stack Expense Tracker Application using a small Java HTTP server and static frontend.

## What it is
- Backend: plain Java (`src/*.java`) using `com.sun.net.httpserver.HttpServer`.
- Persistence: simple flat file `expenses.txt` with lines `id|category|amount|date`.
- Frontend: static files in `web/` (`index.html`, `script.js`, `style.css`) that call the backend API.

## Files
- `src/Expense.java` - model for an expense and helpers to convert to/from file/JSON.
- `src/ExpenseManager.java` - business logic, in-memory list, load/save to `expenses.txt`, analytics.
- `src/ExpenseServer.java` - small HTTP server, API routes, and static-file fallbacks.
- `web/` - frontend UI and client-side logic.
- `expenses.txt` - storage file (created/updated by the app).

## Run locally
1. Ensure you have a JDK installed (JDK 11+ recommended).
2. From the project root run:

```bash
javac src/*.java
java -cp src ExpenseServer
```

3. Open http://localhost:8000 in your browser.

Notes:
- Compile from the project root so the `src` folder is on the classpath.
- If you get compile errors, verify you are using a recent JDK and that the source files are unchanged.

## How it works (short)
- On startup `ExpenseManager` loads `expenses.txt` (or seeds demo data) and the server registers handlers.
- Frontend fetches `/api/expenses` and `/api/stats` and renders the UI; POST to `/api/expenses` to add and DELETE to remove.

## Why these choices
- Zero external dependencies: easy to run and inspect.
- File-based persistence keeps the demo simple and editable by hand.
- Clear separation: model (`Expense`), logic (`ExpenseManager`), HTTP/routing (`ExpenseServer`), and UI (`web/`).

## Improvements (next steps)
- Use a JSON library (Gson/Jackson) for robust parsing and serialization.
- Replace flat-file storage with SQLite/Postgres for concurrency and reliability.
- Improve routing (use path params like `/api/expenses/{id}`) and proper HTTP status codes for errors.
- Add validation, input sanitization, and detailed error responses.
- Add unit tests for `ExpenseManager` and integration tests for the API.

## Troubleshooting
- If the server can't read `web/` files, the server falls back to embedded CSS/JS/HTML (still works).
- Make sure `expenses.txt` is writable by the user running the server.

---
