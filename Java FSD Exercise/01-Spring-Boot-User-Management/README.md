# Spring Boot User Management Application

A Java FSD Exercise 01 project built with Spring Boot, MongoDB, Maven, and REST APIs.

## Features
- Create, list, view, update, and delete users
- Validate name and email
- Normalize email addresses to lowercase
- Reject duplicate email addresses
- Centralized API error responses
- Unit tests for service-layer behavior

## Technology
- Java 21
- Spring Boot 3.5.6
- Spring Web
- Spring Data MongoDB
- Jakarta Bean Validation
- Maven
- JUnit 5 and Mockito

## Prerequisites
1. JDK 21 installed.
2. MongoDB running locally, or a MongoDB Atlas database URI.
3. Maven installed and available as `mvn`.

## Configure MongoDB
Default local URI:
`mongodb://localhost:27017/user_management`

To use a different MongoDB instance, set `MONGODB_URI` before running the application.

Windows PowerShell example:
```powershell
$env:MONGODB_URI="mongodb://localhost:27017/user_management"
```

Do not commit real credentials or secrets.

## Run locally
From this folder:
```bash
mvn spring-boot:run
```

Base URL: `http://localhost:8080/api/users`

## Run tests
```bash
mvn test
```

## API endpoints
| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/users` | Create user |
| GET | `/api/users` | List users |
| GET | `/api/users/{id}` | Get user by ID |
| PUT | `/api/users/{id}` | Update user |
| DELETE | `/api/users/{id}` | Delete user |

### Example JSON
```json
{
  "name": "Sai Sravan",
  "email": "sravan@example.com",
  "phone": "9876543210"
}
```

## Project structure
```text
Java FSD Exercise/
├── .gitignore
└── 01-Spring-Boot-User-Management/
    ├── pom.xml
    ├── README.md
    ├── User-Management-Guide.html
    └── src/
        ├── main/
        │   ├── java/com/example/usermanagement/
        │   │   ├── controller/
        │   │   ├── dto/
        │   │   ├── exception/
        │   │   ├── model/
        │   │   ├── repository/
        │   │   ├── service/
        │   │   └── UserManagementApplication.java
        │   └── resources/application.properties
        └── test/
            └── java/com/example/usermanagement/service/UserServiceTest.java
```

## Scope note
This starter implements CRUD user management. Authentication, passwords, JWT, and role-based authorization are not included because the supplied Exercise 01 PDF does not specify them.
