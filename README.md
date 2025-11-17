# Process Card Approval Workflow System

A Spring Boot application implementing a configurable approval workflow for process cards with role-based access control.

## Features

- **Configurable Approval Workflows**: Define multi-stage approval processes with customizable stages
- **Role-Based Access Control**: Three predefined roles (Process Engineer, Quality Lead, Production Manager)
- **Workflow Engine**: Manages task creation, status transitions, and approval lifecycle
- **REST API**: Complete set of endpoints for workflow management
- **Version Control Integration**: Gates publishing until all approvals are complete
- **Document Generation**: Automatic document creation upon approval completion
- **Notification System**: Placeholder service for task notifications and escalations

## Architecture

### Status Flow

```
DRAFT → SUBMITTED → IN_REVIEW → APPROVED/REJECTED → PUBLISHED
```

### Approval Stages

1. **Process Engineer Review**: Initial engineering review
2. **Quality Lead Review**: Quality assurance validation
3. **Production Manager Approval**: Final management approval

## Technology Stack

- Java 17
- Spring Boot 3.2.0
- Spring Security (Role-based access control)
- Spring Data JPA
- H2 Database (in-memory for development/testing)
- Lombok
- JUnit 5

## Getting Started

### Prerequisites

- Java 17 or higher
- Maven 3.6+

### Build and Run

```bash
# Build the project
mvn clean install

# Run the application
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

### Test Users

Three test users are preconfigured:

| Username | Password     | Role                |
|----------|--------------|---------------------|
| engineer | engineer123  | PROCESS_ENGINEER    |
| quality  | quality123   | QUALITY_LEAD        |
| manager  | manager123   | PRODUCTION_MANAGER  |

## API Endpoints

### Process Cards

- `POST /api/process-cards` - Create a new process card
- `GET /api/process-cards` - Get all process cards
- `GET /api/process-cards/{id}` - Get a specific process card
- `PUT /api/process-cards/{id}` - Update a process card
- `POST /api/process-cards/{id}/submit` - Submit for approval
- `POST /api/process-cards/{id}/publish` - Publish an approved card

### Approvals

- `GET /api/approvals/pending` - Get pending approvals for current user's role
- `GET /api/approvals/pending/{role}` - Get pending approvals by role (Manager only)
- `POST /api/approvals/{taskId}/approve` - Approve a task
- `POST /api/approvals/{taskId}/reject` - Reject a task

### Example: Create and Submit a Process Card

```bash
# 1. Create a process card (as engineer)
curl -X POST http://localhost:8080/api/process-cards \
  -u engineer:engineer123 \
  -H "Content-Type: application/json" \
  -d '{
    "title": "New Manufacturing Process",
    "description": "Updated assembly procedure",
    "content": "Detailed process steps..."
  }'

# 2. Submit for approval (as engineer)
curl -X POST http://localhost:8080/api/process-cards/1/submit \
  -u engineer:engineer123 \
  -H "Content-Type: application/json" \
  -d '{}'

# 3. Get pending approvals (as engineer)
curl -X GET http://localhost:8080/api/approvals/pending \
  -u engineer:engineer123

# 4. Approve task (as engineer)
curl -X POST http://localhost:8080/api/approvals/1/approve \
  -u engineer:engineer123 \
  -H "Content-Type: application/json" \
  -d '{
    "approved": true,
    "comment": "Engineering review complete - looks good"
  }'

# 5. Approve as quality lead
curl -X POST http://localhost:8080/api/approvals/2/approve \
  -u quality:quality123 \
  -H "Content-Type: application/json" \
  -d '{
    "approved": true,
    "comment": "Quality standards met"
  }'

# 6. Final approval as manager
curl -X POST http://localhost:8080/api/approvals/3/approve \
  -u manager:manager123 \
  -H "Content-Type: application/json" \
  -d '{
    "approved": true,
    "comment": "Approved for production"
  }'

# 7. Publish the approved card (as manager)
curl -X POST http://localhost:8080/api/process-cards/1/publish \
  -u manager:manager123
```

## Security

The application uses Spring Security with HTTP Basic authentication and role-based access control:

- **PROCESS_ENGINEER**: Can create, update, and submit process cards; approve engineer-level tasks
- **QUALITY_LEAD**: Can approve quality-level tasks
- **PRODUCTION_MANAGER**: Can approve manager-level tasks, publish approved cards, view all pending approvals

## Testing

Run the test suite:

```bash
mvn test
```

### Test Coverage

- **WorkflowEngineServiceTest**: Tests workflow transitions, approvals, and rejections
- **ApprovalControllerTest**: Tests REST endpoints and role enforcement
- **ProcessCardControllerTest**: Tests process card CRUD operations and security
- **ApprovalWorkflowIntegrationTest**: End-to-end workflow scenarios

## Database

The application uses H2 in-memory database. Access the H2 console at:

```
http://localhost:8080/h2-console
```

Connection details:
- JDBC URL: `jdbc:h2:mem:approvaldb`
- Username: `sa`
- Password: (empty)

## Key Design Decisions

1. **Configurable Workflows**: Workflows are stored in the database and can be extended with new stages
2. **Gate Pattern**: Version control and document generation are gated until all required approvals complete
3. **Role-Based Tasks**: Tasks are assigned to roles rather than specific users for flexibility
4. **Status Persistence**: All status changes are persisted with timestamps and audit trails
5. **Rejection Handling**: Any rejection cancels all pending tasks and returns card to rejected state

## Future Enhancements

- Implement actual email notification service
- Add task escalation based on due dates
- Support for parallel approval stages
- Webhook integration for external systems
- Audit log for all workflow actions
- Custom workflow builder UI
