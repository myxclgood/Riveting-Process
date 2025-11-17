# Process Management System

A Spring Boot application with MyBatis-Plus for managing process cards, steps, parameters, and dependencies.

## Features

- **Process Card Management**: Create, read, update, and delete process cards
- **Nested Entities**: Support for steps, parameters, and dependencies within process cards
- **Draft/Edit States**: Process cards support DRAFT, PUBLISHED, and ARCHIVED states
- **Dependency Validation**: 
  - No circular dependencies allowed
  - Predecessors must have lower step order
  - Self-dependencies are prevented
- **Version-Aware**: Process cards are versioned
- **RESTful API**: Full CRUD operations with JSON contracts
- **OpenAPI Documentation**: Swagger UI for API exploration

## Technology Stack

- **Framework**: Spring Boot 3.2.0
- **Java**: 17
- **ORM**: MyBatis-Plus 3.5.5
- **Database**: H2 (in-memory for dev), MySQL support
- **Mapping**: MapStruct 1.5.5
- **API Documentation**: SpringDoc OpenAPI 2.3.0
- **Testing**: JUnit 5, MockMvc

## Getting Started

### Prerequisites

- Java 17 or higher
- Maven 3.6 or higher

### Build and Run

```bash
# Build the project
mvn clean install

# Run the application
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

### Access API Documentation

Once the application is running, access the Swagger UI at:
```
http://localhost:8080/swagger-ui.html
```

OpenAPI JSON specification:
```
http://localhost:8080/v3/api-docs
```

### H2 Console (Development)

Access the H2 database console at:
```
http://localhost:8080/h2-console
```

Connection details:
- JDBC URL: `jdbc:h2:mem:processdb`
- Username: `sa`
- Password: (empty)

## API Endpoints

### Process Cards

- `POST /api/v1/process-cards` - Create a new process card
- `GET /api/v1/process-cards/{id}` - Get a process card by ID
- `GET /api/v1/process-cards` - Get all process cards (paginated)
- `PUT /api/v1/process-cards/{id}` - Update a process card
- `DELETE /api/v1/process-cards/{id}` - Delete a process card

## Example API Usage

### Create a Process Card

```json
POST /api/v1/process-cards
{
  "name": "Data Processing Pipeline",
  "description": "Complete data pipeline",
  "status": "DRAFT",
  "steps": [
    {
      "name": "Read Data",
      "description": "Read input data",
      "stepOrder": 1,
      "parameters": [
        {
          "name": "input_file",
          "parameterType": "STRING",
          "required": true,
          "description": "Input file path"
        }
      ]
    },
    {
      "name": "Process Data",
      "description": "Process the data",
      "stepOrder": 2,
      "parameters": [
        {
          "name": "output_file",
          "parameterType": "STRING",
          "required": true,
          "description": "Output file path"
        }
      ],
      "dependencies": [
        {
          "predecessorStepId": 1
        }
      ]
    }
  ]
}
```

### Update a Process Card

```json
PUT /api/v1/process-cards/1
{
  "name": "Updated Pipeline",
  "description": "Updated description",
  "status": "PUBLISHED",
  "steps": [...]
}
```

## Database Schema

### process_card
- `id` - Primary key
- `name` - Process card name
- `description` - Description
- `version` - Version number
- `status` - Status (DRAFT, PUBLISHED, ARCHIVED)
- `created_at` - Creation timestamp
- `updated_at` - Update timestamp
- `deleted` - Soft delete flag

### process_step
- `id` - Primary key
- `process_card_id` - Foreign key to process_card
- `name` - Step name
- `description` - Description
- `step_order` - Order in the process
- `created_at` - Creation timestamp
- `updated_at` - Update timestamp
- `deleted` - Soft delete flag

### process_parameter
- `id` - Primary key
- `step_id` - Foreign key to process_step
- `name` - Parameter name
- `parameter_type` - Parameter type (STRING, INTEGER, etc.)
- `default_value` - Default value
- `required` - Required flag
- `description` - Description
- `created_at` - Creation timestamp
- `updated_at` - Update timestamp
- `deleted` - Soft delete flag

### process_dependency
- `id` - Primary key
- `step_id` - Foreign key to process_step
- `predecessor_step_id` - Foreign key to predecessor step
- `created_at` - Creation timestamp
- `deleted` - Soft delete flag

## Validation Rules

1. **Process Card**:
   - Name is required
   - Default status is DRAFT
   - Default version is 1

2. **Steps**:
   - Name is required
   - Step order is required and must be non-negative
   - Step orders must be unique within a process card

3. **Parameters**:
   - Name is required
   - Parameter type is required
   - Required flag is required

4. **Dependencies**:
   - Predecessor step ID is required
   - Predecessor must exist
   - Predecessor must have a lower step order
   - No self-dependencies
   - No circular dependencies

## Testing

### Run Tests

```bash
# Run all tests
mvn test

# Run with coverage
mvn test jacoco:report
```

### Test Coverage

- Unit tests for service layer
- Integration tests for REST controllers
- Validation tests for business rules
- Dependency cycle detection tests

## Configuration

Configuration can be customized in `src/main/resources/application.yml`

For production use with MySQL:

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/processdb
    driver-class-name: com.mysql.cj.jdbc.Driver
    username: your_username
    password: your_password
```

## License

MIT License
