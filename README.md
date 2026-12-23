# Contact Management System

A web-based Contact Management System developed using Java and Spring Boot. The application allows users to manage personal contacts through a simple and user-friendly interface.

## Features

- Create new contacts
- View all saved contacts
- View detailed contact information
- Update existing contacts
- Delete contacts
- Search contacts by first name, last name, or phone number
- Validate user input
- Prevent duplicate phone numbers
- Store contact information in PostgreSQL

## Technologies

| Technology | Purpose |
|---|---|
| Java 21 | Programming language |
| Spring Boot 4.2.0 | Application framework |
| Spring MVC | Web layer |
| Spring Data JPA | Data persistence |
| Hibernate | ORM |
| PostgreSQL | Main database |
| H2 Database | Testing database |
| Thymeleaf | Server-side HTML rendering |
| Bootstrap | User interface styling |
| Maven | Dependency management and build |
| JUnit & Mockito | Automated testing |
| Spring REST Docs | API and HTTP documentation |
| Asciidoctor | HTML documentation generation |

## Project Architecture

The project follows a layered architecture to separate responsibilities.

```text
com.example.contactmanager
│
├── controller
│   ├── ContactController
│   └── HomeController
│
├── service
│   ├── ContactService
│   └── impl
│       └── ContactServiceImpl
│
├── repository
│   └── ContactRepository
│
├── model
│   └── Contact
│
├── dto
│   └── ContactDto
│
├── mapper
│   └── ContactMapper
│
└── exception
    ├── ContactNotFoundException
    ├── DuplicatePhoneException
    └── GlobalExceptionHandler
```

## Prerequisites

Before running the project, make sure you have installed:

- JDK 21
- PostgreSQL
- IntelliJ IDEA or another Java IDE

## Database Configuration

1. Create a PostgreSQL database named `contact_manager`.
2. Configure the database connection in `src/main/resources/application.properties`.

Example configuration:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/contact_manager
spring.datasource.username=postgres
spring.datasource.password=${DB_PASSWORD}

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
```

Set the `DB_PASSWORD` environment variable to your PostgreSQL password.

**Do not commit real database passwords or other secrets to GitHub.**

## Running the Application

Clone the repository:

```bash
git clone YOUR_REPOSITORY_URL
```

Navigate to the project directory:

```bash
cd contact-management-system
```

Run the application on Windows:

```powershell
$env:DB_PASSWORD="YOUR_POSTGRES_PASSWORD"
.\mvnw.cmd spring-boot:run
```

The application will be available at:

```text
http://localhost:8080
```

## Running Tests

Execute all tests using:

```powershell
.\mvnw.cmd clean verify
```

The project uses H2 as an in-memory database for repository integration tests.

## Documentation

The project uses Spring REST Docs and Asciidoctor to generate technical documentation.

After executing:

```powershell
.\mvnw.cmd clean package
```

Generated HTML documentation is expected at:

```text
target/generated-docs/index.html
```

## Main Application Pages

| Page | URL |
|---|---|
| Home | `/` |
| Contacts List | `/contacts` |
| Add Contact | `/contacts/new` |
| Search Contacts | `/contacts/search` |

## Author

Developed as an academic software engineering project.

## System Architecture

The following diagram illustrates the layered architecture of the Contact Management System and the interaction between its main components.

```mermaid
flowchart TD
    U["User"] --> UI["Thymeleaf UI"]
    UI --> C["ContactController"]
    C --> DTO["ContactDto"]
    C --> M["ContactMapper"]
    M --> S["ContactService Interface"]
    S --> I["ContactServiceImpl"]
    I --> R["ContactRepository"]
    R --> DB[("PostgreSQL")]

    C -.-> E["GlobalExceptionHandler"]
    I -.-> EX["Custom Exceptions"]
```