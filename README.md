# Search API

A comprehensive REST API for searching Process Cards, Documents, and ITP (Inspection and Test) Plans with advanced filtering, pagination, and sorting capabilities.

## Features

- **Search Endpoints** for three entity types:
  - Process Cards
  - Documents
  - ITP Plans

- **Advanced Filtering**:
  - Status filter
  - Version filter
  - Owner filter
  - Date range filter (start/end dates)
  - Keyword search (across text fields)

- **Pagination & Sorting**:
  - Configurable page size and page number
  - Sort by any field
  - Ascending or descending order

- **Dashboard Views**:
  - Combined views with aggregated data
  - Process cards with approval state and latest version

- **Performance Optimized**:
  - Database indexes on commonly filtered fields
  - MyBatis-Plus for efficient query construction

## Technology Stack

- **Spring Boot 3.2.0** - Application framework
- **MyBatis-Plus 3.5.5** - Database ORM with dynamic query support
- **H2 Database** - In-memory database for development and testing
- **SpringDoc OpenAPI 2.3.0** - API documentation (Swagger)
- **JUnit 5** - Integration testing
- **Lombok** - Code generation
- **Java 17** - Programming language

## Getting Started

### Prerequisites

- Java 17 or higher
- Maven 3.6+

### Running the Application

```bash
mvn spring-boot:run
```

The application will start on `http://localhost:8080/api`

### API Documentation

Once the application is running, access the interactive API documentation:

- **Swagger UI**: http://localhost:8080/api/swagger-ui.html
- **OpenAPI Spec**: http://localhost:8080/api/api-docs

### H2 Database Console

Access the H2 database console for development:

- **URL**: http://localhost:8080/api/h2-console
- **JDBC URL**: jdbc:h2:mem:searchdb
- **Username**: sa
- **Password**: (leave empty)

## API Endpoints

### Process Cards

#### Search Process Cards
```
GET /api/v1/process-cards/search
```

**Query Parameters:**
- `status` (optional) - Filter by status (e.g., ACTIVE, DRAFT, INACTIVE)
- `version` (optional) - Filter by version (e.g., 1.0, 2.1)
- `owner` (optional) - Filter by owner username
- `startDate` (optional) - Filter by start date (ISO 8601 format)
- `endDate` (optional) - Filter by end date (ISO 8601 format)
- `keyword` (optional) - Search across name and description
- `page` (optional, default: 0) - Page number (0-indexed)
- `size` (optional, default: 10) - Page size
- `sortBy` (optional, default: createdDate) - Field to sort by
- `sortDirection` (optional, default: DESC) - Sort direction (ASC/DESC)

**Example:**
```bash
curl "http://localhost:8080/api/v1/process-cards/search?status=ACTIVE&owner=john.doe&page=0&size=10&sortBy=createdDate&sortDirection=DESC"
```

#### Search Process Cards with Details (Dashboard View)
```
GET /api/v1/process-cards/search/with-details
```

Returns process cards with additional details including approval state and counts.

### Documents

#### Search Documents
```
GET /api/v1/documents/search
```

**Query Parameters:** (same as Process Cards)

**Example:**
```bash
curl "http://localhost:8080/api/v1/documents/search?status=PUBLISHED&keyword=specification&page=0&size=10"
```

### ITP Plans

#### Search ITP Plans
```
GET /api/v1/itp-plans/search
```

**Query Parameters:** (same as Process Cards)

**Example:**
```bash
curl "http://localhost:8080/api/v1/itp-plans/search?status=APPROVED&version=1.0&page=0&size=10"
```

## Response Format

All search endpoints return a paginated response with the following structure:

```json
{
  "content": [...],           // Array of results
  "page": 0,                  // Current page number (0-indexed)
  "size": 10,                 // Page size
  "totalElements": 50,        // Total number of results
  "totalPages": 5,            // Total number of pages
  "first": true,              // Whether this is the first page
  "last": false               // Whether this is the last page
}
```

## Database Schema

### Process Cards Table
- Indexed fields: status, version, owner, created_date, updated_date, approval_state
- Composite index: (status, version, owner)

### Documents Table
- Indexed fields: status, version, owner, created_date, updated_date, document_type
- Composite index: (status, version, owner)

### ITP Plans Table
- Indexed fields: status, version, owner, created_date, updated_date, test_type
- Composite index: (status, version, owner)

## Testing

Run all integration tests:

```bash
mvn test
```

The test suite includes:
- Filter validation tests
- Pagination tests
- Sorting tests
- Combined filter/pagination/sorting tests
- Date range filter tests
- Keyword search tests

## Building for Production

```bash
mvn clean package
```

The executable JAR will be created in the `target/` directory.

Run the JAR:
```bash
java -jar target/search-api-1.0.0.jar
```

## Performance Considerations

- All commonly filtered fields are indexed for optimal query performance
- Composite indexes support multi-field filtering
- MyBatis-Plus QueryWrapper builds efficient SQL queries
- Pagination limits result set size for large datasets

## Sample Data

The application includes sample data for testing:
- 5 Process Cards
- 5 Documents
- 5 ITP Plans

Sample data covers various statuses, versions, and owners to demonstrate filtering capabilities.

## License

Apache 2.0
