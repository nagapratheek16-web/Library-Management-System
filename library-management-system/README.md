# Library Management System

Full-stack Library Management System using Java 17, Spring Boot, Spring Security, JWT, React, and MongoDB.

## Features
- Admin/Librarian and Student roles
- JWT authentication with BCrypt password hashing
- Book and student CRUD
- Issue/return workflow, maximum 3 active loans per student
- Duplicate active-issue prevention
- Due dates, ₹5/day overdue fine calculation
- Persistent transaction history
- Search and filtering
- Responsive React interface

## Prerequisites
- Java 17+
- Maven 3.9+
- Node.js 20+
- MongoDB 6+ (local or Atlas)

## Run backend
1. `cd backend`
2. Copy `.env.example` values into your environment (or edit `src/main/resources/application.properties`).
3. Set `MONGODB_URI`, `JWT_SECRET`, and `CORS_ORIGIN`.
4. Run `mvn spring-boot:run`
5. API runs at `http://localhost:8080`

The first registered user is not automatically an administrator. Create a user, then promote the account's `role` to `ADMIN` in MongoDB, or register the first admin using the controlled setup described below. For a local demo, set `APP_BOOTSTRAP_ADMIN=true` and configure `BOOTSTRAP_ADMIN_EMAIL` and `BOOTSTRAP_ADMIN_PASSWORD`; the startup runner creates that admin only if the email does not exist. Disable bootstrap after setup.

## Run frontend
1. `cd frontend`
2. `npm install`
3. Copy `.env.example` to `.env`
4. `npm run dev`
5. Open `http://localhost:5173`

## API overview
- `POST /api/auth/register`
- `POST /api/auth/login`
- `GET /api/auth/me`
- `GET/POST/PUT/DELETE /api/books`
- `GET/POST/PUT/DELETE /api/students`
- `POST /api/transactions/issue`
- `POST /api/transactions/{id}/return`
- `GET /api/transactions`
- `GET /api/transactions/my`

All `/api/books`, `/api/students`, and transaction management endpoints require ADMIN or LIBRARIAN, except public book browsing (`GET /api/books`) and a student's own transaction history (`GET /api/transactions/my`).

## Data model
MongoDB collections: `users`, `books`, `students`, `transactions`.

## Notes
This is a runnable starter implementation. Before production deployment, add email verification/password reset, rate limiting, audit logging, backups, monitoring, and a managed secret store. Never commit real credentials.
