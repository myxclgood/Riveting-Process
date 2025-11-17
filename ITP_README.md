# ITP (Inspection and Test Plan) Management

## Overview

The ITP management system automatically generates Inspection and Test Plans when process card versions are published. It provides comprehensive tracking of checkpoint statuses, audit trails, and document regeneration flags.

## Features

- **Automatic Generation**: ITP plans are automatically created when a process card version is published
- **Step Bindings**: Each ITP plan contains checkpoints mapped to process steps
- **Status Management**: Track checkpoint status (PENDING, IN_PROGRESS, PASSED, FAILED, SKIPPED, NOT_APPLICABLE)
- **Manual Adjustments**: Update checkpoint statuses, add notes, and track inspectors
- **Audit Trail**: Complete history of all checkpoint changes
- **Document Integration**: Flags when documents need regeneration based on checkpoint changes

## Domain Model

### Entities

- **ItpPlan**: Main ITP entity linked to a process card version
  - Contains multiple checkpoints
  - Tracks document regeneration requirements
  - Linked to specific card and version

- **ItpStepCheckpoint**: Checkpoint for each process step
  - Status tracking
  - Inspector information
  - Notes and inspection timestamps
  - Document regeneration flag

- **ItpCheckpointStatus**: Enum for checkpoint states
  - PENDING: Not yet inspected
  - IN_PROGRESS: Currently being inspected
  - PASSED: Inspection successful
  - FAILED: Inspection failed
  - SKIPPED: Checkpoint skipped
  - NOT_APPLICABLE: Not applicable to this execution

- **ItpAuditLog**: Audit trail for ITP changes
  - Tracks all checkpoint updates
  - Records who made changes and when
  - Includes reason for changes

## API Endpoints

### Get ITP Plans

#### Get ITP Plan by ID
```
GET /api/itp/:itpId
```

Returns details of a specific ITP plan including all checkpoints.

**Response:**
```json
{
  "id": "itp-uuid",
  "cardId": "card-uuid",
  "versionId": "version-uuid",
  "versionNumber": 1,
  "name": "ITP - Process Name (v1)",
  "description": "Inspection and Test Plan for Process Name",
  "checkpoints": [
    {
      "id": "checkpoint-uuid",
      "stepId": "step-uuid",
      "stepName": "Step 1",
      "stepOrder": 1,
      "status": "PENDING",
      "requiresDocument": true,
      "documentRegenerationNeeded": false
    }
  ],
  "createdAt": "2024-01-01T00:00:00.000Z",
  "updatedAt": "2024-01-01T00:00:00.000Z",
  "createdBy": "user-1",
  "documentRegenerationRequired": false
}
```

#### Get All ITP Plans for a Card
```
GET /api/itp/card/:cardId
```

Returns all ITP plans associated with a process card, sorted by version number (newest first).

#### Get ITP Plan by Version
```
GET /api/itp/version/:versionId
```

Returns the ITP plan for a specific process card version.

### Update Checkpoints

#### Update Single Checkpoint
```
PUT /api/itp/:itpId/checkpoints/:checkpointId
Headers: x-user-id: <user-id>
```

**Request Body:**
```json
{
  "status": "PASSED",
  "notes": "Inspection completed successfully",
  "inspectedBy": "inspector-1",
  "reason": "Quality check passed"
}
```

All fields are optional. When status is set to PASSED or FAILED, the `inspectedAt` timestamp is automatically set.

#### Update Multiple Checkpoints
```
PUT /api/itp/:itpId/checkpoints
Headers: x-user-id: <user-id>
```

**Request Body:**
```json
{
  "checkpoints": [
    {
      "checkpointId": "checkpoint-1",
      "status": "PASSED",
      "notes": "Step 1 completed"
    },
    {
      "checkpointId": "checkpoint-2",
      "status": "FAILED",
      "notes": "Step 2 needs rework"
    }
  ],
  "reason": "Batch inspection"
}
```

### Document Management

#### Clear Document Regeneration Flag
```
DELETE /api/itp/:itpId/checkpoints/:checkpointId/document-flag
Headers: x-user-id: <user-id>
```

Clears the document regeneration flag for a specific checkpoint after documents have been regenerated.

### Audit Trail

#### Get ITP History
```
GET /api/itp/:itpId/history
```

Returns the complete audit history for an ITP plan.

**Response:**
```json
[
  {
    "id": "audit-uuid",
    "itpPlanId": "itp-uuid",
    "action": "CHECKPOINT_UPDATED",
    "checkpointId": "checkpoint-uuid",
    "oldValue": { "status": "PENDING" },
    "newValue": { "status": "PASSED" },
    "performedBy": "user-1",
    "timestamp": "2024-01-01T00:00:00.000Z",
    "reason": "Quality check passed"
  }
]
```

## Auto-Generation Flow

When a process card version is published:

1. The `VersionService.publishVersion()` method is called
2. After successful publication, `ItpService.generateItpFromVersion()` is automatically invoked
3. An ITP plan is created with checkpoints for each step in the version
4. Checkpoints inherit properties from steps:
   - Step ID and name
   - Order
   - Document requirement (based on whether step has parameters)
5. All checkpoints start with status `PENDING`
6. An audit log entry is created for ITP creation

## Document Regeneration

The system tracks when documents need to be regenerated:

1. **Checkpoint Level**: Each checkpoint has a `documentRegenerationNeeded` flag
2. **ITP Level**: The ITP plan has a `documentRegenerationRequired` flag
3. **Trigger**: When a checkpoint with `requiresDocument: true` has its status updated
4. **Clearing**: Use the document-flag endpoint to clear the flag after regeneration
5. **Aggregation**: The ITP-level flag is cleared only when all checkpoints have their flags cleared

## Integration with Process Cards

- ITP plans are version-specific
- Each published version gets its own ITP plan
- Multiple versions of the same card will have separate ITP plans
- ITP plans are read-only once created (except for checkpoint updates)
- Deleting a version does not automatically delete its ITP plan

## Business Rules

1. **One ITP per Version**: Each version can only have one ITP plan
2. **Auto-Creation**: ITP plans cannot be manually created, only auto-generated
3. **Checkpoint Immutability**: Checkpoint structure (steps) cannot be changed after creation
4. **Status Transitions**: Any status can transition to any other status
5. **Audit Requirement**: All checkpoint updates must include user identification
6. **Timestamp Management**: System automatically sets `inspectedAt` for PASSED/FAILED statuses

## Usage Examples

### Scenario: Quality Inspection Flow

```bash
# 1. Create and publish a process card (ITP is auto-generated)
curl -X POST http://localhost:3000/api/process-cards \
  -H "Content-Type: application/json" \
  -H "x-user-id: manager-1" \
  -d '{
    "name": "Manufacturing Process",
    "description": "Widget manufacturing steps"
  }'

# Get version ID from response, update with steps
curl -X PUT http://localhost:3000/api/versions/{versionId} \
  -H "Content-Type: application/json" \
  -H "x-user-id: manager-1" \
  -d '{
    "name": "Manufacturing Process",
    "description": "Widget manufacturing steps",
    "steps": [
      {
        "id": "step-1",
        "name": "Material Inspection",
        "description": "Verify raw materials",
        "order": 1,
        "parameters": [{"id": "p1", "name": "Temperature", "type": "number", "required": true}]
      }
    ]
  }'

# Publish the version (ITP auto-generated)
curl -X POST http://localhost:3000/api/versions/{versionId}/publish \
  -H "x-user-id: manager-1"

# 2. Get the ITP plan
curl http://localhost:3000/api/itp/version/{versionId}

# 3. Inspector updates checkpoint
curl -X PUT http://localhost:3000/api/itp/{itpId}/checkpoints/{checkpointId} \
  -H "Content-Type: application/json" \
  -H "x-user-id: inspector-1" \
  -d '{
    "status": "PASSED",
    "notes": "All materials within specification",
    "inspectedBy": "inspector-1",
    "reason": "Regular quality check"
  }'

# 4. View audit history
curl http://localhost:3000/api/itp/{itpId}/history

# 5. After document regeneration, clear the flag
curl -X DELETE http://localhost:3000/api/itp/{itpId}/checkpoints/{checkpointId}/document-flag \
  -H "x-user-id: document-system"
```

## Testing

The implementation includes comprehensive tests:

### Unit Tests (ItpService.test.ts)
- ITP generation from versions
- Checkpoint updates (single and batch)
- Document regeneration flag management
- Audit trail creation
- Error handling

### Integration Tests (itp.integration.test.ts)
- Auto-generation on version publish
- API endpoint functionality
- End-to-end workflows
- Multiple version scenarios
- Document flag lifecycle

## Architecture

```
┌─────────────────────────────────────────┐
│         Version Published               │
└─────────────────┬───────────────────────┘
                  │
                  ▼
      ┌───────────────────────┐
      │  VersionService       │
      │  publishVersion()     │
      └───────────┬───────────┘
                  │
                  ▼
      ┌───────────────────────┐
      │  ItpService           │
      │  generateItpFromVer() │
      └───────────┬───────────┘
                  │
                  ▼
      ┌───────────────────────┐
      │  ItpPlan Created      │
      │  - Checkpoints        │
      │  - Audit Log          │
      └───────────────────────┘
```

## Future Enhancements

- Approval workflows for checkpoint updates
- Checkpoint dependencies (one checkpoint blocks another)
- Bulk status updates with filters
- Checkpoint templates for common process types
- Integration with external document management systems
- Real-time notifications on checkpoint changes
- Checkpoint due dates and SLA tracking
- Statistical analysis of checkpoint pass/fail rates
