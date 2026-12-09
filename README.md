# Java FSD Exercise — Spring Boot User Management

This repository contains Exercise 01, a REST API for creating, viewing, updating, and deleting users with Spring Boot and MongoDB Atlas.

## Requirements
- JDK 21 or newer (JDK 24 is also suitable)
- Apache Maven 3.9+
- MongoDB Atlas account and a database user
- VS Code (recommended) or another Java IDE

## Quick start
1. Open `01-Spring-Boot-User-Management` in VS Code (the folder containing `pom.xml`).
2. Set the environment variable `MONGODB_URI` to your MongoDB Atlas connection string. See `User-Management-Guide.html` for the full beginner guide.
3. Run `mvn clean test`.
4. Run `mvn spring-boot:run`.
5. Open `http://localhost:8080/api/users` or the Swagger page at `http://localhost:8080/swagger-ui/index.html`.

Do not commit passwords, Atlas connection strings, or `.env` files. The project uses `MONGODB_URI` with a safe local default for the configuration template.
