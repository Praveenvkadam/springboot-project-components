# Spring Boot Project Components

A multi-module Spring Boot project containing reusable components for authentication and PDF processing.

## Project Structure

```
springboot-project-components/
├── auth/                 # Authentication module (JWT + Spring Security)
├── springpdf/
│   └── pdfadd/          # PDF processing module (PDFBox + Cloudinary)
└── README.md
```

## Modules

### 1. Auth Module (`auth/`)

Authentication and authorization service built with Spring Security and JWT.

**Tech Stack:**
- Spring Boot 4.0.6
- Spring Security
- JWT (JJWT 0.11.5)
- PostgreSQL
- Spring Data JPA
- Lombok
- Swagger/OpenAPI (springdoc 2.8.8)
- Spring Actuator

**Features:**
- User registration and login
- JWT token-based authentication
- Forgot password functionality
- Profile update
- Role-based authorization
- Global exception handling
- API documentation with Swagger UI

**API Endpoints:**
- `POST /api/auth/register` - User registration
- `POST /api/auth/login` - User login
- `POST /api/auth/forgot-password` - Forgot password
- `PUT /api/auth/profile` - Update profile

**Configuration:** `auth/src/main/resources/application.properties`

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/mydb
spring.datasource.username=postgres
spring.jpa.hibernate.ddl-auto=update
jwt.secret=<your-secret-key>
jwt.expiration=86400000
```

**Swagger UI:** http://localhost:8080/swagger-ui.html

---

### 2. PDF Add Module (`springpdf/pdfadd/`)

PDF processing service with cloud storage integration.

**Tech Stack:**
- Spring Boot 4.0.3
- PDFBox 2.0.29
- Cloudinary
- MySQL
- Spring Data JPA
- Lombok

**Features:**
- PDF upload and processing
- Cloudinary integration for file storage
- PDF metadata management
- REST API for PDF operations

**Configuration:** `springpdf/pdfadd/src/main/resources/application.properties`

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/pdf
spring.datasource.username=root
cloudinary.cloud-name=<your-cloud-name>
cloudinary.api-key=<your-api-key>
cloudinary.api-secret=<your-api-secret>
```

---

## Prerequisites

- Java 17 or higher
- Maven 3.6+
- PostgreSQL (for auth module)
- MySQL (for pdfadd module)
- Cloudinary account (for pdfadd module)

## Building and Running

### Build all modules
```bash
mvn clean install
```

### Run Auth Module
```bash
cd auth
mvn spring-boot:run
```
Default port: 8080

### Run PDF Add Module
```bash
cd springpdf/pdfadd
mvn spring-boot:run
```
Default port: 8080 (configure `server.port` in properties if running both simultaneously)

## Database Setup

### PostgreSQL (Auth Module)
```sql
CREATE DATABASE mydb;
```

### MySQL (PDF Module)
```sql
CREATE DATABASE pdf;
```

## Configuration

Update the following files with your local configuration:

1. `auth/src/main/resources/application.properties` - Database credentials, JWT secret
2. `springpdf/pdfadd/src/main/resources/application.properties` - Database credentials, Cloudinary keys

## Technologies Used

| Technology | Auth Module | PDF Module |
|------------|-------------|------------|
| Spring Boot | 4.0.6 | 4.0.3 |
| Java | 17 | 17 |
| Database | PostgreSQL | MySQL |
| Security | Spring Security + JWT | - |
| PDF Processing | - | Apache PDFBox |
| Cloud Storage | - | Cloudinary |
| Documentation | Swagger/OpenAPI | - |
| Monitoring | Spring Actuator | - |

## License

This project is available for educational and commercial use.

## Author

For issues and contributions, please create an issue in the repository.
