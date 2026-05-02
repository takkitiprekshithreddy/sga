# 📚 Book Author Manager — Spring Boot Application

A Spring Boot web application to manage **Books** and **Authors** with full CRUD operations, JSP views, and JPA relationships.

## Project Structure

```
src/
├── main/
│   ├── java/com/library/
│   │   ├── BookAuthorManagerApplication.java   ← Main entry point
│   │   ├── config/
│   │   │   └── DataInitializer.java            ← Seeds 10 Authors + 10 Books
│   │   ├── controller/
│   │   │   ├── HomeController.java
│   │   │   ├── AuthorController.java           ← CRUD for Authors
│   │   │   └── BookController.java             ← CRUD for Books
│   │   ├── dto/
│   │   │   └── BookAuthorDTO.java              ← Inner Join result DTO
│   │   ├── entity/
│   │   │   ├── Author.java                     ← @Entity, @OneToMany
│   │   │   └── Book.java                       ← @Entity, @ManyToOne
│   │   ├── exception/
│   │   │   ├── ResourceNotFoundException.java
│   │   │   └── DuplicateResourceException.java
│   │   ├── repository/
│   │   │   ├── AuthorRepository.java           ← JpaRepository + custom @Query
│   │   │   └── BookRepository.java             ← JpaRepository + INNER JOIN query
│   │   └── service/
│   │       ├── AuthorService.java
│   │       └── BookService.java
│   ├── resources/
│   │   └── application.properties
│   └── webapp/
│       ├── css/style.css
│       └── WEB-INF/views/
│           ├── authors/
│           │   ├── list.jsp
│           │   └── form.jsp
│           └── books/
│               ├── list.jsp
│               └── form.jsp
└── test/
    └── java/com/library/
        ├── repository/RepositoryTest.java      ← @DataJpaTest tests
        └── service/ServiceTest.java            ← Mockito unit tests
```

## Entity Relationship

```
Author (1) ──────── (Many) Book
   @OneToMany             @ManyToOne
```

| Author     | Book            |
|------------|-----------------|
| id (PK)    | id (PK)         |
| name       | title           |
| nationality| isbn (UNIQUE)   |
| birthYear  | publicationYear |
| bio        | genre           |
|            | price           |
|            | author_id (FK)  |

## Running the Application

### Prerequisites
- Java 17+
- Maven 3.6+

### Steps

```bash
# From the project root
mvn spring-boot:run
```

Then open: **http://localhost:8080**

### H2 Console
Available at: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:librarydb`
- Username: `sa`  |  Password: *(empty)*

## Running Tests

```bash
mvn test
```

## Features

-  **Create** — Add new Authors and Books via forms
-  **Read** — List all records; Books list uses a custom JPQL **INNER JOIN** query
-  **Update** — Edit existing Authors and Books
- **Delete** — Remove records
- **Validation** — Bean validation with form error display
- **Exception Handling** — Duplicate ISBN detection, ResourceNotFoundException
- **Sample Data** — 10 Authors + 10 Books loaded at startup
- **Unit Tests** — Repository (`@DataJpaTest`) + Service (Mockito)
- **Dark UI** — Glassmorphism dark theme with CSS animations
