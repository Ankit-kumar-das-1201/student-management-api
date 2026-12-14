# Student Management API

A RESTful backend API built with **Java**, **Spring Boot**, **Spring Security**, and **PostgreSQL** for managing student records, roles, and user accounts with **JWT** and **Google OAuth2 / OIDC** authentication.

---

## Features

- **User Registration & Login**: Local user registration (`UserRegisterRequest` / `UserRegisterResponse`) with BCrypt password hashing and credential authentication via `DaoAuthenticationProvider` and `CustomUserDetailsService`.
- **JWT Authentication**: Issues HS256-signed JWT access tokens (`JwtEncoder` / `JwtDecoder`) with `authorities` claims and configurable issuer and expiry (`900` seconds).
- **Google OAuth2 / OIDC Sign-In**: Supports Google authentication via `CustomOidcUserService` (`openid`, `profile`, `email` scopes).
- **User & Role Management**: Role-based access (`Role`, `RoleController`, `RoleService`) and authenticated user profile retrieval (`/api/v1/users/me`).
- **Student Management (CRUD & Search)**: Paginated student listing, creation, updates, deletion, and filtering by name, age, and email, documented with Springdoc OpenAPI (`@Tag`).

---

## Tech Stack

- **Language**: Java
- **Framework**: Spring Boot (`com.ankit.studentmanagement`)
- **Security**: Spring Security (`SecurityFilterChain`, `DaoAuthenticationProvider`, OAuth2 Client, OAuth2 Resource Server JWT)
- **Database**: PostgreSQL (`student_management`)
- **ORM**: Spring Data JPA / Hibernate
- **API Docs**: Springdoc OpenAPI / Swagger

---

## Project Structure

```text
src/main/java/com/ankit/studentmanagement
├── config/          # SecurityConfig (SecurityFilterChain, PasswordEncoder, JwtEncoder/Decoder)
├── controller/      # AuthController, UserController, RoleController, StudentController
├── dto/
│   ├── request/     # LoginRequest, UserRegisterRequest, StudentRequest
│   └── response/    # LoginResponse, UserRegisterResponse, UserProfileResponse, StudentResponse
├── entity/          # User, Role, Student
├── exception/       # Custom exceptions and global exception handling
├── repository/      # UserRepository, RoleRepository, StudentRepository
├── security/        # Security utilities and helpers
├── service/         # AuthService, JwtService, RoleService, StudentService
│   └── impl/        # Service implementations (CustomUserDetailsService, CustomOidcUserService, etc.)
├── util/            # Helper utilities
└── validation/      # Custom request validators
```

---

## API Endpoints

### Authentication (`/api/v1/auth`)
| Method | Endpoint | Description | Request Body | Response |
| :--- | :--- | :--- | :--- | :--- |
| `POST` | `/api/v1/auth/register` | Register a new user account | `UserRegisterRequest` | `200 OK` (`UserRegisterResponse`) |
| `POST` | `/api/v1/auth/login` | Authenticate user and generate a JWT token | `LoginRequest` (`username`, `password`) | `200 OK` (`LoginResponse` with `token`) |
| `GET` | `/oauth2/authorization/google` | Initiate Google OAuth2 / OIDC login | — | Redirects to Google Sign-In |

### User Profile (`/api/v1/users`)
| Method | Endpoint | Description | Access |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/v1/users/me` | Get the currently authenticated user's profile (`UserProfileResponse`) | Authenticated |

### Students (`/api/v1/students`)
All endpoints below require authentication (`Bearer <token>`).

| Method | Endpoint | Description | Parameters / Body | Response |
| :--- | :--- | :--- | :--- | :--- |
| `GET` | `/api/v1/students` | Get all students (paginated) | Query: `page`, `size`, `sort` (`Pageable`) | `200 OK` (`Page<StudentResponse>`) |
| `GET` | `/api/v1/students/{id}` | Get a student by ID | Path: `id` (`Integer`) | `200 OK` (`StudentResponse`) |
| `POST` | `/api/v1/students` | Create a new student | Body: `StudentRequest` (`@Valid`) | `201 Created` (`StudentResponse`) |
| `PUT` | `/api/v1/students/{id}` | Update an existing student | Path: `id`, Body: `StudentRequest` (`@Valid`) | `200 OK` (`StudentResponse`) |
| `DELETE` | `/api/v1/students/{id}` | Delete a student by ID | Path: `id` (`Integer`) | `204 No Content` |
| `GET` | `/api/v1/students/search` | Search students by name | Query: `name` (`String`) | `200 OK` (`List<StudentResponse>`) |
| `GET` | `/api/v1/students/filter/older-than` | Find students older than a given age | Query: `age` (`Integer`) | `200 OK` (`List<StudentResponse>`) |
| `GET` | `/api/v1/students/by-email` | Find a student by email | Query: `email` (`String`) | `200 OK` (`StudentResponse`) |

---

## Setup & Running Locally

### 1. Prerequisites
- Java 21+
- Maven
- PostgreSQL

### 2. Database & Environment Variables
Create a PostgreSQL database named `student_management`, then configure the following environment variables before running the application:

| Variable | Description | Example |
| :--- | :--- | :--- |
| `DB_USERNAME` | PostgreSQL database username | `postgres` |
| `DB_PASSWORD` | PostgreSQL database password | `your_postgres_password` |
| `JWT_SECRET` | Base64-encoded 256-bit secret key for signing JWTs | `your_base64_secret_key` |
| `GOOGLE_CLIENT_ID` | Google OAuth2 Client ID | `your_google_client_id` |
| `GOOGLE_CLIENT_SECRET` | Google OAuth2 Client Secret | `your_google_client_secret` |

### 3. Run the Application
```bash
mvn spring-boot:run
```

The API runs at `http://localhost:8080`.

---

## Usage (JWT Authorization)

1. Register via `POST /api/v1/auth/register` and log in via `POST /api/v1/auth/login` to receive your JWT token.
2. Pass the token in the `Authorization` header on protected requests:
   ```http
   Authorization: Bearer <your_jwt_token>
   ```
