# Riveting Process Application

A Spring Boot 2.x application for process management with role-based approval control, document generation, and database migration support.

## Technology Stack

- **Java**: 1.8
- **Spring Boot**: 2.7.18
- **Build Tool**: Maven
- **Database**: H2 (development), configurable for production
- **ORM**: MyBatis-Plus
- **Security**: Spring Security with role-based access control
- **Database Migration**: Flyway
- **Document Generation**: Apache POI, OpenHTMLtoPDF
- **DTO Mapping**: MapStruct
- **Code Generation**: Lombok

## Prerequisites

- Java Development Kit (JDK) 1.8 or higher
- Apache Maven 3.6+ (or use the Maven wrapper included)
- Network access to download dependencies

## Project Structure

```
process/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/riveting/process/
│   │   │       ├── config/          # Configuration classes
│   │   │       └── ProcessApplication.java
│   │   └── resources/
│   │       ├── db/migration/        # Flyway migration scripts
│   │       ├── application.yml      # Main configuration
│   │       ├── application-dev.yml  # Development profile
│   │       └── application-prod.yml # Production profile
│   └── test/
│       ├── java/
│       │   └── com/riveting/process/
│       └── resources/
├── pom.xml
└── README.md
```

## Configuration

### Environment Variables

The application supports configuration via environment variables:

- `ACTIVE_PROFILE`: Active Spring profile (default: `dev`)
- `SERVER_PORT`: Server port (default: `8080`)
- `DB_URL`: Database URL (default: `jdbc:h2:mem:testdb`)
- `DB_USERNAME`: Database username (default: `sa`)
- `DB_PASSWORD`: Database password (default: `password`)
- `DB_DRIVER`: Database driver class (default: `org.h2.Driver`)
- `SECURITY_USER`: Basic auth username (default: `admin`)
- `SECURITY_PASSWORD`: Basic auth password (default: `admin123`)
- `LOG_FILE`: Log file location (default: `logs/application.log`)

### Profiles

- **dev**: Development profile with H2 in-memory database and debug logging
- **prod**: Production profile requiring explicit database configuration

## Building the Application

```bash
# Clean and build
mvn clean install

# Build without running tests
mvn clean install -DskipTests

# Run tests only
mvn test
```

## Running the Application

### Using Maven

```bash
# Run with default (dev) profile
mvn spring-boot:run

# Run with specific profile
mvn spring-boot:run -Dspring-boot.run.profiles=dev

# Run with environment variables
SERVER_PORT=8081 mvn spring-boot:run
```

### Using JAR

```bash
# Build the JAR
mvn clean package

# Run the JAR
java -jar target/process-0.0.1-SNAPSHOT.jar

# Run with specific profile
java -jar target/process-0.0.1-SNAPSHOT.jar --spring.profiles.active=prod
```

## Endpoints

### Health Check

The application exposes actuator endpoints for monitoring:

- **Health**: `http://localhost:8080/actuator/health`
- **Info**: `http://localhost:8080/actuator/info`
- **Metrics**: `http://localhost:8080/actuator/metrics`

### H2 Console (Development Only)

Access the H2 database console at: `http://localhost:8080/h2-console`

- **JDBC URL**: `jdbc:h2:mem:devdb`
- **Username**: `sa`
- **Password**: `password`

## Security

The application uses Spring Security with HTTP Basic authentication:

- Health endpoints (`/actuator/health`, `/actuator/info`) are publicly accessible
- H2 Console is accessible without authentication in development mode
- All other endpoints require authentication

### Default Credentials (Development)

- **Username**: `admin`
- **Password**: `admin123`

**⚠️ Change these credentials for production environments!**

## Database Migrations

Flyway is configured to automatically run database migrations on startup.

Migration scripts should be placed in: `src/main/resources/db/migration/`

Naming convention: `V{version}__{description}.sql`

Example: `V1__initial_schema.sql`

## Development

### Adding Dependencies

Edit `pom.xml` and add the required dependency, then run:

```bash
mvn clean install
```

### Creating Database Migrations

1. Create a new SQL file in `src/main/resources/db/migration/`
2. Follow the naming convention: `V{version}__{description}.sql`
3. Restart the application to apply the migration

### Using Lombok

The project uses Lombok to reduce boilerplate code. Ensure your IDE has the Lombok plugin installed.

### Using MapStruct

MapStruct is configured for DTO mapping. Create mapper interfaces annotated with `@Mapper(componentModel = "spring")`.

## Testing

```bash
# Run all tests
mvn test

# Run tests with coverage
mvn clean test jacoco:report

# Run specific test class
mvn test -Dtest=ProcessApplicationTests
```

## Troubleshooting

### Port Already in Use

If port 8080 is already in use, change the port:

```bash
mvn spring-boot:run -Dspring-boot.run.arguments=--server.port=8081
```

### Database Connection Issues

Check your database configuration in `application.yml` or set the appropriate environment variables.

### Dependency Resolution Issues

Clear your Maven cache and rebuild:

```bash
rm -rf ~/.m2/repository
mvn clean install
```

## License

Copyright © 2024 Riveting Process. All rights reserved.
