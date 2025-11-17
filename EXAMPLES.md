# Usage Examples

This document provides comprehensive examples of using the Process Card Version Control System.

## Quick Start

### 1. Create a Process Card

When you create a new process card, an initial draft version (v1) is automatically created:

```bash
curl -X POST http://localhost:3000/api/process-cards \
  -H "Content-Type: application/json" \
  -H "x-user-id: user123" \
  -d '{
    "name": "Employee Onboarding",
    "description": "Complete workflow for onboarding new employees"
  }'
```

Response:
```json
{
  "card": {
    "id": "card-uuid",
    "name": "Employee Onboarding",
    "description": "Complete workflow for onboarding new employees",
    "currentVersionId": "version-v1-uuid",
    "createdAt": "2024-01-01T00:00:00.000Z",
    "updatedAt": "2024-01-01T00:00:00.000Z",
    "createdBy": "user123"
  },
  "version": {
    "id": "version-v1-uuid",
    "cardId": "card-uuid",
    "versionNumber": 1,
    "state": "DRAFT",
    "name": "Employee Onboarding",
    "description": "Complete workflow for onboarding new employees",
    "steps": [],
    "createdAt": "2024-01-01T00:00:00.000Z",
    "updatedAt": "2024-01-01T00:00:00.000Z",
    "createdBy": "user123"
  }
}
```

### 2. Update the Draft Version

Add steps and parameters to your draft version:

```bash
curl -X PUT http://localhost:3000/api/versions/version-v1-uuid \
  -H "Content-Type: application/json" \
  -H "x-user-id: user123" \
  -d '{
    "name": "Employee Onboarding Process v1",
    "description": "Initial onboarding workflow",
    "steps": [
      {
        "id": "step-1",
        "name": "Complete HR Paperwork",
        "description": "Employee fills out all required HR forms",
        "order": 1,
        "parameters": [
          {
            "id": "param-1",
            "name": "Employee Name",
            "type": "string",
            "required": true,
            "description": "Full legal name of the employee"
          },
          {
            "id": "param-2",
            "name": "Start Date",
            "type": "date",
            "required": true,
            "description": "First day of employment"
          }
        ]
      },
      {
        "id": "step-2",
        "name": "IT Setup",
        "description": "Provision computer, email, and access credentials",
        "order": 2,
        "parameters": [
          {
            "id": "param-3",
            "name": "Email Address",
            "type": "email",
            "required": true
          },
          {
            "id": "param-4",
            "name": "Department",
            "type": "string",
            "required": true
          }
        ]
      },
      {
        "id": "step-3",
        "name": "Manager Meet & Greet",
        "description": "Introduction meeting with direct manager",
        "order": 3,
        "parameters": []
      }
    ]
  }'
```

### 3. Publish the Version

Once you're satisfied with the draft, publish it to make it available:

```bash
curl -X POST http://localhost:3000/api/versions/version-v1-uuid/publish \
  -H "x-user-id: user123"
```

Response:
```json
{
  "id": "version-v1-uuid",
  "cardId": "card-uuid",
  "versionNumber": 1,
  "state": "PUBLISHED",
  "name": "Employee Onboarding Process v1",
  "description": "Initial onboarding workflow",
  "steps": [...],
  "createdAt": "2024-01-01T00:00:00.000Z",
  "updatedAt": "2024-01-01T00:00:01.000Z",
  "publishedAt": "2024-01-01T00:00:01.000Z",
  "createdBy": "user123"
}
```

### 4. Create a New Version

After publishing, create a new draft version for further changes:

```bash
curl -X POST http://localhost:3000/api/cards/card-uuid/versions \
  -H "x-user-id: user123"
```

This creates version 2 as a DRAFT, copying all content from version 1.

### 5. Modify the New Version

Update the new draft with changes:

```bash
curl -X PUT http://localhost:3000/api/versions/version-v2-uuid \
  -H "Content-Type: application/json" \
  -H "x-user-id: user123" \
  -d '{
    "steps": [
      {
        "id": "step-1",
        "name": "Complete HR Paperwork",
        "description": "Employee fills out all required HR forms",
        "order": 1,
        "parameters": [...]
      },
      {
        "id": "step-2",
        "name": "IT Setup",
        "description": "Provision computer, email, and access credentials",
        "order": 2,
        "parameters": [...]
      },
      {
        "id": "step-3",
        "name": "Manager Meet & Greet",
        "description": "Introduction meeting with direct manager",
        "order": 3,
        "parameters": []
      },
      {
        "id": "step-4",
        "name": "Benefits Enrollment",
        "description": "Enroll in health insurance and 401k",
        "order": 4,
        "parameters": [
          {
            "id": "param-5",
            "name": "Insurance Plan",
            "type": "string",
            "required": true,
            "description": "Selected health insurance plan"
          }
        ]
      }
    ]
  }'
```

### 6. Compare Versions

Generate a diff to see what changed between versions:

```bash
curl http://localhost:3000/api/versions/version-v1-uuid/diff/version-v2-uuid
```

Response:
```json
{
  "fromVersionId": "version-v1-uuid",
  "toVersionId": "version-v2-uuid",
  "fromVersionNumber": 1,
  "toVersionNumber": 2,
  "cardDiffs": [],
  "stepDiffs": [
    {
      "stepId": "step-4",
      "changeType": "added",
      "newValue": {
        "id": "step-4",
        "name": "Benefits Enrollment",
        "description": "Enroll in health insurance and 401k",
        "order": 4,
        "parameters": [...]
      }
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

### 7. View Version History

Get all versions for a card:

```bash
curl http://localhost:3000/api/cards/card-uuid/versions
```

Response (sorted by version number, newest first):
```json
[
  {
    "id": "version-v2-uuid",
    "versionNumber": 2,
    "state": "DRAFT",
    "name": "Employee Onboarding Process v2",
    ...
  },
  {
    "id": "version-v1-uuid",
    "versionNumber": 1,
    "state": "PUBLISHED",
    "name": "Employee Onboarding Process v1",
    "publishedAt": "2024-01-01T00:00:01.000Z",
    ...
  }
]
```

### 8. Rollback a Version

Cancel or archive a version:

```bash
curl -X POST http://localhost:3000/api/versions/version-v2-uuid/rollback \
  -H "x-user-id: user123"
```

Response:
```json
{
  "id": "version-v2-uuid",
  "versionNumber": 2,
  "state": "ARCHIVED",
  ...
}
```

## Advanced Scenarios

### Scenario 1: Iterative Development

1. Create card with v1 draft
2. Add initial steps to v1
3. Publish v1
4. Create v2 draft
5. Add more steps to v2
6. Publish v2
7. Create v3 draft
8. Modify existing steps in v3
9. Compare v2 and v3 to review changes
10. Publish v3

### Scenario 2: Review and Rollback

1. Create card with v1 draft
2. Add steps to v1
3. Publish v1
4. Create v2 draft
5. Make experimental changes
6. Review v1 vs v2 diff
7. Decide changes aren't needed
8. Rollback v2
9. v1 remains as the latest published version

### Scenario 3: Complex Diff Analysis

```bash
# Create v1 with 3 steps
# Publish v1
# Create v2
# Remove step 2
# Modify step 1 parameters
# Add step 4
# Generate diff

curl http://localhost:3000/api/versions/v1-uuid/diff/v2-uuid
```

Response shows:
```json
{
  "stepDiffs": [
    {
      "stepId": "step-1",
      "changeType": "modified",
      "parameterDiffs": [
        {
          "parameterId": "param-1",
          "field": "required",
          "oldValue": true,
          "newValue": false
        }
      ]
    },
    {
      "stepId": "step-2",
      "changeType": "removed",
      "oldValue": {...}
    },
    {
      "stepId": "step-4",
      "changeType": "added",
      "newValue": {...}
    }
  ],
  "summary": {
    "stepsAdded": 1,
    "stepsRemoved": 1,
    "stepsModified": 1,
    "parametersChanged": 1
  }
}
```

## Business Rules Enforcement

### Publishing Validation

Attempting to publish without required fields:

```bash
# Try to publish version without steps
curl -X POST http://localhost:3000/api/versions/version-uuid/publish \
  -H "x-user-id: user123"
```

Response (400 Bad Request):
```json
{
  "error": "Cannot publish version: at least one step is required"
}
```

### Editing Locked Versions

Attempting to edit a published version:

```bash
# Try to update a published version
curl -X PUT http://localhost:3000/api/versions/published-version-uuid \
  -H "Content-Type: application/json" \
  -H "x-user-id: user123" \
  -d '{"name": "New Name"}'
```

Response (400 Bad Request):
```json
{
  "error": "Cannot update version: version is PUBLISHED, only DRAFT versions can be edited"
}
```

### Multiple Drafts Prevention

Attempting to create multiple drafts:

```bash
# Try to create second draft when one already exists
curl -X POST http://localhost:3000/api/cards/card-uuid/versions \
  -H "x-user-id: user123"
```

Response (400 Bad Request):
```json
{
  "error": "Cannot create new version: a draft version already exists"
}
```

## Testing with cURL

Complete test script:

```bash
#!/bin/bash

BASE_URL="http://localhost:3000/api"
USER_ID="test-user"

echo "1. Creating process card..."
RESPONSE=$(curl -s -X POST $BASE_URL/process-cards \
  -H "Content-Type: application/json" \
  -H "x-user-id: $USER_ID" \
  -d '{"name": "Test Process", "description": "Test Description"}')

CARD_ID=$(echo $RESPONSE | jq -r '.card.id')
VERSION_ID=$(echo $RESPONSE | jq -r '.version.id')

echo "Card ID: $CARD_ID"
echo "Version ID: $VERSION_ID"

echo -e "\n2. Updating draft version..."
curl -s -X PUT $BASE_URL/versions/$VERSION_ID \
  -H "Content-Type: application/json" \
  -H "x-user-id: $USER_ID" \
  -d '{
    "steps": [{
      "id": "step1",
      "name": "Step 1",
      "description": "First step",
      "order": 1,
      "parameters": []
    }]
  }' | jq

echo -e "\n3. Publishing version..."
curl -s -X POST $BASE_URL/versions/$VERSION_ID/publish \
  -H "x-user-id: $USER_ID" | jq

echo -e "\n4. Creating new version..."
curl -s -X POST $BASE_URL/cards/$CARD_ID/versions \
  -H "x-user-id: $USER_ID" | jq

echo -e "\n5. Getting version history..."
curl -s $BASE_URL/cards/$CARD_ID/versions | jq

echo -e "\nDone!"
```

## Integration with External Systems

### Webhook Pattern

```javascript
// After publishing a version, notify external systems
async function publishAndNotify(versionId, userId) {
  const publishResponse = await fetch(
    `http://localhost:3000/api/versions/${versionId}/publish`,
    {
      method: 'POST',
      headers: { 'x-user-id': userId }
    }
  );
  
  const version = await publishResponse.json();
  
  // Notify external systems
  await notifyWorkflowEngine(version);
  await updateDocumentation(version);
  await sendNotifications(version);
}
```

### Audit Trail Query

```javascript
// Query version history for compliance
async function getAuditTrail(cardId) {
  const response = await fetch(
    `http://localhost:3000/api/cards/${cardId}/versions`
  );
  
  const versions = await response.json();
  
  return versions.map(v => ({
    version: v.versionNumber,
    state: v.state,
    publishedAt: v.publishedAt,
    createdBy: v.createdBy
  }));
}
```
