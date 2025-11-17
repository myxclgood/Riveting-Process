# Process Card Version Control System

A comprehensive version control system for managing process cards with full versioning, snapshots, diffs, audit trails, and automatic ITP (Inspection and Test Plan) generation.

## Features

- **Version Management**: Create, update, and manage multiple versions of process cards
- **State Management**: Support for DRAFT, PUBLISHED, and ARCHIVED version states
- **Locking**: Published versions are immutable and locked from further edits
- **Version History**: Complete audit trail and version history tracking
- **Diff Generation**: Compare any two versions with structured diff output
- **Business Rules**: Enforce publish rules including validation of required fields
- **Audit Events**: All state transitions emit audit events for compliance
- **ITP Management**: Automatic generation of Inspection and Test Plans when versions are published
- **Checkpoint Tracking**: Monitor and update checkpoint statuses with full audit trail
- **Document Integration**: Track when documents need regeneration based on checkpoint changes

## Architecture

```
src/
├── domain/
│   ├── entities/          # Domain entities (ProcessCard, ProcessCardVersion, etc.)
│   └── services/          # Business logic (VersionService, DiffService)
├── infrastructure/
│   └── repositories/      # Data access layer (in-memory implementations)
├── api/
│   ├── controllers/       # HTTP request handlers
│   └── routes/           # API route definitions
└── tests/                # Comprehensive test suite
```

## Domain Model

### Entities

- **ProcessCard**: The main card entity
- **ProcessCardVersion**: Versioned snapshot of a card
- **ProcessStep**: Steps within a process card
- **ProcessParameter**: Parameters for each step
- **AuditLog**: Audit trail for version state transitions
- **VersionDiff**: Structured differences between versions
- **ItpPlan**: Inspection and Test Plan linked to a version
- **ItpStepCheckpoint**: Checkpoint for each process step
- **ItpAuditLog**: Audit trail for ITP checkpoint changes

### Version States

- **DRAFT**: Editable version, can be modified
- **PUBLISHED**: Locked, immutable version ready for use
- **ARCHIVED**: Rolled back or cancelled version

## API Endpoints

### Process Cards

- `POST /api/process-cards` - Create new card (with initial draft version)
- `GET /api/process-cards` - Get all cards
- `GET /api/process-cards/:id` - Get card by ID
- `PUT /api/process-cards/:id` - Update card metadata
- `DELETE /api/process-cards/:id` - Delete card

### Versions

- `POST /api/cards/:cardId/versions` - Create new draft version
- `GET /api/cards/:cardId/versions` - Get version history for a card
- `GET /api/versions/:versionId` - Get specific version
- `PUT /api/versions/:versionId` - Update draft version
- `POST /api/versions/:versionId/publish` - Publish draft version
- `POST /api/versions/:versionId/rollback` - Rollback/cancel version
- `GET /api/versions/:v1/diff/:v2` - Get diff between two versions

### ITP (Inspection and Test Plans)

- `GET /api/itp/:itpId` - Get specific ITP plan
- `GET /api/itp/card/:cardId` - Get all ITP plans for a card
- `GET /api/itp/version/:versionId` - Get ITP plan for a version
- `PUT /api/itp/:itpId/checkpoints/:checkpointId` - Update checkpoint
- `PUT /api/itp/:itpId/checkpoints` - Update multiple checkpoints
- `DELETE /api/itp/:itpId/checkpoints/:checkpointId/document-flag` - Clear document regeneration flag
- `GET /api/itp/:itpId/history` - Get ITP audit history

### Health Check

- `GET /health` - Health check endpoint

## Business Rules

### Version Creation

- Initial version (v1) is automatically created as DRAFT when creating a new card
- New versions copy content from the latest published version
- Only one DRAFT version per card is allowed at a time
- Version numbers are auto-incremented

### Version Editing

- Only DRAFT versions can be edited
- PUBLISHED versions are immutable and locked
- Updates preserve version number, state, and creation metadata

### Version Publishing

Required validations before publishing:
- Name must be non-empty
- Description must be non-empty
- At least one step is required
- All steps must have names

### Version Rollback

- Can rollback DRAFT or PUBLISHED versions
- Rollback changes state to ARCHIVED
- Cannot rollback already ARCHIVED versions

### ITP (Inspection and Test Plan)

- ITP plans are automatically generated when a version is published
- Each ITP contains checkpoints for all steps in the version
- Checkpoints track inspection status (PENDING, IN_PROGRESS, PASSED, FAILED, SKIPPED, NOT_APPLICABLE)
- Manual checkpoint adjustments are audited
- Document regeneration flags alert when ITP documents need updating
- Complete audit trail for all checkpoint changes

## Usage Examples

### Create a Process Card

```bash
curl -X POST http://localhost:3000/api/process-cards \
  -H "Content-Type: application/json" \
  -H "x-user-id: user123" \
  -d '{
    "name": "Onboarding Process",
    "description": "Employee onboarding workflow"
  }'
```

### Update Draft Version

```bash
curl -X PUT http://localhost:3000/api/versions/{versionId} \
  -H "Content-Type: application/json" \
  -H "x-user-id: user123" \
  -d '{
    "name": "Updated Onboarding Process",
    "steps": [
      {
        "id": "step1",
        "name": "Complete Paperwork",
        "description": "Fill out HR forms",
        "order": 1,
        "parameters": [
          {
            "id": "param1",
            "name": "Employee Name",
            "type": "string",
            "required": true
          }
        ]
      }
    ]
  }'
```

### Publish Version

```bash
curl -X POST http://localhost:3000/api/versions/{versionId}/publish \
  -H "x-user-id: user123"
```

### Get Version Diff

```bash
curl http://localhost:3000/api/versions/{version1Id}/diff/{version2Id}
```

Response:
```json
{
  "fromVersionId": "...",
  "toVersionId": "...",
  "fromVersionNumber": 1,
  "toVersionNumber": 2,
  "cardDiffs": [
    {
      "field": "name",
      "oldValue": "Old Name",
      "newValue": "New Name"
    }
  ],
  "stepDiffs": [
    {
      "stepId": "step1",
      "changeType": "added",
      "newValue": { ... }
    }
  ],
  "summary": {
    "stepsAdded": 1,
    "stepsRemoved": 0,
    "stepsModified": 0,
    "parametersChanged": 0
  }
}
```

## Installation

```bash
npm install
```

## Running the Application

```bash
# Development mode
npm run dev

# Production mode
npm run build
npm start
```

## Testing

```bash
# Run all tests with coverage
npm test

# Run tests in watch mode
npm run test -- --watch
```

## Test Coverage

The project includes comprehensive tests covering:

- **Version Lifecycle Tests**: Creation, update, publish, rollback flows
- **Locking Enforcement Tests**: Verifying immutability of published versions
- **Diff Generation Tests**: Testing all types of changes (card metadata, steps, parameters)
- **Business Rules Tests**: Validation rules for publishing
- **Integration Tests**: End-to-end API testing
- **Audit Event Tests**: Verifying audit trail completeness

## Development

```bash
# Lint code
npm run lint

# Format code
npm run format

# Build TypeScript
npm run build
```

## Project Structure

```
process-card-version-control/
├── src/
│   ├── domain/
│   │   ├── entities/
│   │   │   ├── ProcessCard.ts
│   │   │   ├── ProcessCardVersion.ts
│   │   │   ├── ProcessStep.ts
│   │   │   ├── ProcessParameter.ts
│   │   │   ├── VersionState.ts
│   │   │   ├── VersionDiff.ts
│   │   │   └── AuditLog.ts
│   │   └── services/
│   │       ├── ProcessCardService.ts
│   │       ├── VersionService.ts
│   │       ├── DiffService.ts
│   │       └── *.test.ts
│   ├── infrastructure/
│   │   └── repositories/
│   │       ├── IProcessCardRepository.ts
│   │       ├── IVersionRepository.ts
│   │       ├── IAuditLogRepository.ts
│   │       ├── InMemoryProcessCardRepository.ts
│   │       ├── InMemoryVersionRepository.ts
│   │       └── InMemoryAuditLogRepository.ts
│   ├── api/
│   │   ├── controllers/
│   │   │   ├── ProcessCardController.ts
│   │   │   └── VersionController.ts
│   │   ├── routes/
│   │   │   ├── processCardRoutes.ts
│   │   │   └── versionRoutes.ts
│   │   └── integration.test.ts
│   ├── app.ts
│   └── index.ts
├── dist/                 # Compiled JavaScript
├── coverage/            # Test coverage reports
├── package.json
├── tsconfig.json
├── jest.config.js
└── README.md
```

## Key Design Decisions

1. **Immutable Snapshots**: Each version stores a complete, immutable snapshot of the process card state
2. **Deep Copy on Create**: When creating new versions, we deep copy the content to prevent reference issues
3. **Single Draft Rule**: Only one draft version per card prevents confusion and conflicting edits
4. **State Machine**: Clear state transitions (DRAFT → PUBLISHED, any → ARCHIVED)
5. **Audit Trail**: All state transitions emit audit events for compliance and debugging
6. **Comprehensive Diffs**: Structured diffs at card, step, and parameter levels for clear change tracking

## Future Enhancements

- Database persistence (PostgreSQL/MongoDB)
- User authentication and authorization
- Concurrent edit detection and conflict resolution
- Version branching and merging
- Approval workflows for publishing
- Scheduled publishing
- Version tagging and labels
- Full-text search across versions
- Export/import functionality
- REST API documentation (Swagger/OpenAPI)

## License

MIT
