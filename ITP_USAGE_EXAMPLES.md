# ITP Usage Examples

This document provides practical examples of using the ITP (Inspection and Test Plan) management system.

## Table of Contents
1. [Basic Workflow](#basic-workflow)
2. [Quality Inspection Scenario](#quality-inspection-scenario)
3. [Batch Updates](#batch-updates)
4. [Document Integration](#document-integration)
5. [Audit Trail Analysis](#audit-trail-analysis)
6. [Multi-Version Management](#multi-version-management)

## Basic Workflow

### Step 1: Create and Publish a Process Card

```bash
# 1. Create a new process card
curl -X POST http://localhost:3000/api/process-cards \
  -H "Content-Type: application/json" \
  -H "x-user-id: engineer-1" \
  -d '{
    "name": "Widget Assembly Process",
    "description": "Standard assembly process for widget production"
  }'

# Response: { card: {...}, version: { id: "v-123", state: "DRAFT", ... } }
```

### Step 2: Add Process Steps

```bash
# 2. Update the draft version with process steps
curl -X PUT http://localhost:3000/api/versions/v-123 \
  -H "Content-Type: application/json" \
  -H "x-user-id: engineer-1" \
  -d '{
    "name": "Widget Assembly Process",
    "description": "Standard assembly process for widget production",
    "steps": [
      {
        "id": "step-001",
        "name": "Material Verification",
        "description": "Verify all materials are present and correct",
        "order": 1,
        "parameters": [
          {
            "id": "param-001",
            "name": "Material Checklist",
            "type": "checklist",
            "required": true
          }
        ]
      },
      {
        "id": "step-002",
        "name": "Component Assembly",
        "description": "Assemble main components",
        "order": 2,
        "parameters": [
          {
            "id": "param-002",
            "name": "Torque Specification",
            "type": "number",
            "required": true
          }
        ]
      },
      {
        "id": "step-003",
        "name": "Quality Check",
        "description": "Final quality inspection",
        "order": 3,
        "parameters": []
      }
    ]
  }'
```

### Step 3: Publish and Auto-Generate ITP

```bash
# 3. Publish the version (ITP automatically generated)
curl -X POST http://localhost:3000/api/versions/v-123/publish \
  -H "x-user-id: engineer-1"

# Response: Published version with state: "PUBLISHED"
```

### Step 4: Retrieve the ITP Plan

```bash
# 4. Get the auto-generated ITP
curl http://localhost:3000/api/itp/version/v-123

# Response:
{
  "id": "itp-456",
  "cardId": "card-789",
  "versionId": "v-123",
  "versionNumber": 1,
  "name": "ITP - Widget Assembly Process (v1)",
  "description": "Inspection and Test Plan for Widget Assembly Process",
  "checkpoints": [
    {
      "id": "cp-001",
      "stepId": "step-001",
      "stepName": "Material Verification",
      "stepOrder": 1,
      "status": "PENDING",
      "requiresDocument": true,
      "documentRegenerationNeeded": false
    },
    {
      "id": "cp-002",
      "stepId": "step-002",
      "stepName": "Component Assembly",
      "stepOrder": 2,
      "status": "PENDING",
      "requiresDocument": true,
      "documentRegenerationNeeded": false
    },
    {
      "id": "cp-003",
      "stepId": "step-003",
      "stepName": "Quality Check",
      "stepOrder": 3,
      "status": "PENDING",
      "requiresDocument": false,
      "documentRegenerationNeeded": false
    }
  ],
  "createdAt": "2024-01-15T10:00:00.000Z",
  "updatedAt": "2024-01-15T10:00:00.000Z",
  "createdBy": "engineer-1",
  "documentRegenerationRequired": false
}
```

## Quality Inspection Scenario

### Inspector Reviews First Checkpoint

```bash
# Inspector marks Material Verification as PASSED
curl -X PUT http://localhost:3000/api/itp/itp-456/checkpoints/cp-001 \
  -H "Content-Type: application/json" \
  -H "x-user-id: inspector-smith" \
  -d '{
    "status": "PASSED",
    "notes": "All materials verified and match specifications. Checklist complete.",
    "inspectedBy": "Inspector Smith",
    "reason": "Standard inspection procedure"
  }'

# Response: Updated ITP with checkpoint status changed to PASSED
# Note: documentRegenerationNeeded is now true for this checkpoint
```

### Inspector Finds Issue in Second Checkpoint

```bash
# Mark Component Assembly as FAILED
curl -X PUT http://localhost:3000/api/itp/itp-456/checkpoints/cp-002 \
  -H "Content-Type: application/json" \
  -H "x-user-id: inspector-smith" \
  -d '{
    "status": "FAILED",
    "notes": "Torque measurement out of specification. Requires rework.",
    "inspectedBy": "Inspector Smith",
    "reason": "Quality control check"
  }'
```

### Rework and Re-inspection

```bash
# After rework, update status to IN_PROGRESS
curl -X PUT http://localhost:3000/api/itp/itp-456/checkpoints/cp-002 \
  -H "Content-Type: application/json" \
  -H "x-user-id: technician-jones" \
  -d '{
    "status": "IN_PROGRESS",
    "notes": "Rework in progress. Adjusting torque application.",
    "inspectedBy": "Technician Jones",
    "reason": "Addressing failed inspection"
  }'

# After completion, inspector re-checks
curl -X PUT http://localhost:3000/api/itp/itp-456/checkpoints/cp-002 \
  -H "Content-Type: application/json" \
  -H "x-user-id: inspector-smith" \
  -d '{
    "status": "PASSED",
    "notes": "Rework complete. Torque now within specification.",
    "inspectedBy": "Inspector Smith",
    "reason": "Re-inspection after rework"
  }'
```

### Complete Final Checkpoint

```bash
# Mark final Quality Check as PASSED
curl -X PUT http://localhost:3000/api/itp/itp-456/checkpoints/cp-003 \
  -H "Content-Type: application/json" \
  -H "x-user-id: inspector-smith" \
  -d '{
    "status": "PASSED",
    "notes": "Final quality check complete. All criteria met.",
    "inspectedBy": "Inspector Smith",
    "reason": "Final inspection"
  }'
```

## Batch Updates

### Updating Multiple Checkpoints at Once

```bash
# Quality manager approves multiple checkpoints in one operation
curl -X PUT http://localhost:3000/api/itp/itp-456/checkpoints \
  -H "Content-Type: application/json" \
  -H "x-user-id: qa-manager-johnson" \
  -d '{
    "checkpoints": [
      {
        "checkpointId": "cp-001",
        "status": "PASSED",
        "notes": "Material verification approved"
      },
      {
        "checkpointId": "cp-002",
        "status": "PASSED",
        "notes": "Assembly approved"
      },
      {
        "checkpointId": "cp-003",
        "status": "PASSED",
        "notes": "Quality check approved"
      }
    ],
    "reason": "Batch approval by QA manager"
  }'

# Response: Updated ITP with all checkpoints modified
```

### Skipping Non-Applicable Checkpoints

```bash
# Mark certain checkpoints as not applicable for this execution
curl -X PUT http://localhost:3000/api/itp/itp-456/checkpoints \
  -H "Content-Type: application/json" \
  -H "x-user-id: supervisor-williams" \
  -d '{
    "checkpoints": [
      {
        "checkpointId": "cp-004",
        "status": "NOT_APPLICABLE",
        "notes": "Special materials not used in this batch"
      },
      {
        "checkpointId": "cp-005",
        "status": "SKIPPED",
        "notes": "Step skipped per engineering change notice ECN-2024-001"
      }
    ],
    "reason": "Process variation per approved ECN"
  }'
```

## Document Integration

### Checking Document Regeneration Status

```bash
# Get ITP to check if documents need regeneration
curl http://localhost:3000/api/itp/itp-456

# Check the response for:
# - documentRegenerationRequired: true/false (ITP level)
# - checkpoints[].documentRegenerationNeeded: true/false (checkpoint level)
```

### After Document Regeneration

```bash
# Document system has regenerated documents for checkpoint cp-001
# Clear the regeneration flag
curl -X DELETE http://localhost:3000/api/itp/itp-456/checkpoints/cp-001/document-flag \
  -H "x-user-id: document-system"

# Response: ITP with cp-001.documentRegenerationNeeded = false
```

### Integration Script Example

```javascript
// Pseudo-code for document system integration

async function handleCheckpointUpdate(itpId) {
  // 1. Get the ITP plan
  const itp = await fetch(`/api/itp/${itpId}`).then(r => r.json());
  
  // 2. Check if any documents need regeneration
  if (itp.documentRegenerationRequired) {
    // 3. Find all checkpoints that need document regeneration
    const checkpointsNeedingDocs = itp.checkpoints.filter(
      cp => cp.documentRegenerationNeeded && cp.requiresDocument
    );
    
    // 4. Regenerate documents for each checkpoint
    for (const checkpoint of checkpointsNeedingDocs) {
      console.log(`Regenerating document for checkpoint: ${checkpoint.stepName}`);
      
      // Call your document generation system
      await documentSystem.generate({
        itpId: itp.id,
        checkpointId: checkpoint.id,
        stepName: checkpoint.stepName,
        status: checkpoint.status,
        notes: checkpoint.notes,
        inspectedBy: checkpoint.inspectedBy,
        inspectedAt: checkpoint.inspectedAt
      });
      
      // 5. Clear the regeneration flag
      await fetch(
        `/api/itp/${itpId}/checkpoints/${checkpoint.id}/document-flag`,
        { method: 'DELETE', headers: { 'x-user-id': 'document-system' } }
      );
      
      console.log(`Document regenerated and flag cleared for: ${checkpoint.stepName}`);
    }
  }
}
```

## Audit Trail Analysis

### Retrieving Complete History

```bash
# Get complete audit history for an ITP
curl http://localhost:3000/api/itp/itp-456/history

# Response: Array of audit log entries
[
  {
    "id": "audit-001",
    "itpPlanId": "itp-456",
    "action": "ITP_CREATED",
    "performedBy": "engineer-1",
    "timestamp": "2024-01-15T10:00:00.000Z"
  },
  {
    "id": "audit-002",
    "itpPlanId": "itp-456",
    "action": "CHECKPOINT_UPDATED",
    "checkpointId": "cp-001",
    "oldValue": { "status": "PENDING" },
    "newValue": { "status": "PASSED", "notes": "..." },
    "performedBy": "inspector-smith",
    "timestamp": "2024-01-15T11:30:00.000Z",
    "reason": "Standard inspection procedure"
  },
  {
    "id": "audit-003",
    "itpPlanId": "itp-456",
    "action": "CHECKPOINT_UPDATED",
    "checkpointId": "cp-002",
    "oldValue": { "status": "PENDING" },
    "newValue": { "status": "FAILED", "notes": "..." },
    "performedBy": "inspector-smith",
    "timestamp": "2024-01-15T12:00:00.000Z",
    "reason": "Quality control check"
  }
]
```

### Analyzing Audit Trail

```javascript
// Example: Analyze who performed inspections
async function analyzeInspectors(itpId) {
  const history = await fetch(`/api/itp/${itpId}/history`).then(r => r.json());
  
  const inspectorStats = {};
  
  history.forEach(entry => {
    if (entry.action === 'CHECKPOINT_UPDATED') {
      const inspector = entry.performedBy;
      if (!inspectorStats[inspector]) {
        inspectorStats[inspector] = { total: 0, passed: 0, failed: 0 };
      }
      inspectorStats[inspector].total++;
      if (entry.newValue.status === 'PASSED') inspectorStats[inspector].passed++;
      if (entry.newValue.status === 'FAILED') inspectorStats[inspector].failed++;
    }
  });
  
  return inspectorStats;
}

// Example: Track time between status changes
function calculateInspectionTimes(history) {
  const times = [];
  let lastTimestamp = null;
  
  history.reverse().forEach(entry => {
    if (entry.action === 'CHECKPOINT_UPDATED') {
      if (lastTimestamp) {
        const duration = new Date(entry.timestamp) - new Date(lastTimestamp);
        times.push({
          checkpoint: entry.checkpointId,
          duration: duration / 1000 / 60, // minutes
          from: entry.oldValue.status,
          to: entry.newValue.status
        });
      }
      lastTimestamp = entry.timestamp;
    }
  });
  
  return times;
}
```

## Multi-Version Management

### Comparing ITPs Across Versions

```bash
# Get all ITPs for a process card
curl http://localhost:3000/api/itp/card/card-789

# Response: Array of ITPs sorted by version (newest first)
[
  {
    "id": "itp-789",
    "versionNumber": 3,
    "checkpoints": [...],
    ...
  },
  {
    "id": "itp-456",
    "versionNumber": 2,
    "checkpoints": [...],
    ...
  },
  {
    "id": "itp-123",
    "versionNumber": 1,
    "checkpoints": [...],
    ...
  }
]
```

### Tracking Evolution of Process Quality

```javascript
// Example: Compare checkpoint pass rates across versions
async function compareVersionQuality(cardId) {
  const itps = await fetch(`/api/itp/card/${cardId}`).then(r => r.json());
  
  const versionStats = {};
  
  for (const itp of itps) {
    const passed = itp.checkpoints.filter(cp => cp.status === 'PASSED').length;
    const failed = itp.checkpoints.filter(cp => cp.status === 'FAILED').length;
    const total = itp.checkpoints.length;
    
    versionStats[itp.versionNumber] = {
      total,
      passed,
      failed,
      passRate: (passed / total * 100).toFixed(2) + '%'
    };
  }
  
  return versionStats;
}

// Example output:
// {
//   "1": { total: 5, passed: 4, failed: 1, passRate: "80.00%" },
//   "2": { total: 6, passed: 5, failed: 1, passRate: "83.33%" },
//   "3": { total: 6, passed: 6, failed: 0, passRate: "100.00%" }
// }
```

### Historical Trend Analysis

```javascript
// Track how process quality improves over time
async function processQualityTrend(cardId) {
  const itps = await fetch(`/api/itp/card/${cardId}`).then(r => r.json());
  
  const trend = [];
  
  for (const itp of itps.reverse()) { // Start from oldest
    // Get history for this ITP
    const history = await fetch(`/api/itp/${itp.id}/history`).then(r => r.json());
    
    const failedCheckpoints = history.filter(entry => 
      entry.action === 'CHECKPOINT_UPDATED' && 
      entry.newValue.status === 'FAILED'
    );
    
    trend.push({
      version: itp.versionNumber,
      date: new Date(itp.createdAt),
      totalCheckpoints: itp.checkpoints.length,
      failureCount: failedCheckpoints.length,
      stepsRequiringRework: new Set(
        failedCheckpoints.map(f => f.checkpointId)
      ).size
    });
  }
  
  return trend;
}
```

## Advanced Use Cases

### Workflow Automation

```javascript
// Automated workflow: Notify stakeholders on status changes
async function notifyOnStatusChange(itpId, checkpointId, newStatus) {
  const itp = await fetch(`/api/itp/${itpId}`).then(r => r.json());
  const checkpoint = itp.checkpoints.find(cp => cp.id === checkpointId);
  
  // Notify based on status
  if (newStatus === 'FAILED') {
    await notificationSystem.send({
      to: ['quality-manager@example.com', 'supervisor@example.com'],
      subject: `ITP Checkpoint Failed: ${checkpoint.stepName}`,
      body: `Checkpoint ${checkpoint.stepName} has failed inspection. 
             ITP: ${itp.name}
             Inspector: ${checkpoint.inspectedBy}
             Notes: ${checkpoint.notes}
             Action Required: Review and authorize rework.`
    });
  }
  
  if (newStatus === 'PASSED' && allCheckpointsPassed(itp)) {
    await notificationSystem.send({
      to: ['production-team@example.com'],
      subject: `ITP Complete: ${itp.name}`,
      body: `All checkpoints have passed. Process can proceed to next phase.`
    });
  }
}

function allCheckpointsPassed(itp) {
  return itp.checkpoints.every(cp => 
    cp.status === 'PASSED' || 
    cp.status === 'SKIPPED' || 
    cp.status === 'NOT_APPLICABLE'
  );
}
```

### Scheduled Reporting

```javascript
// Generate daily ITP status report
async function generateDailyReport() {
  // Get all process cards
  const cards = await fetch('/api/process-cards').then(r => r.json());
  
  const report = {
    date: new Date().toISOString(),
    summary: {
      totalITPs: 0,
      completed: 0,
      inProgress: 0,
      failed: 0
    },
    details: []
  };
  
  for (const card of cards) {
    const itps = await fetch(`/api/itp/card/${card.id}`).then(r => r.json());
    
    for (const itp of itps) {
      report.summary.totalITPs++;
      
      const status = calculateITPStatus(itp);
      report.summary[status]++;
      
      if (status === 'failed' || status === 'inProgress') {
        report.details.push({
          itpId: itp.id,
          processName: itp.name,
          status,
          checkpoints: itp.checkpoints.map(cp => ({
            name: cp.stepName,
            status: cp.status
          }))
        });
      }
    }
  }
  
  return report;
}

function calculateITPStatus(itp) {
  const checkpoints = itp.checkpoints;
  const hasFailed = checkpoints.some(cp => cp.status === 'FAILED');
  const allComplete = checkpoints.every(cp => 
    ['PASSED', 'SKIPPED', 'NOT_APPLICABLE'].includes(cp.status)
  );
  
  if (hasFailed) return 'failed';
  if (allComplete) return 'completed';
  return 'inProgress';
}
```

## Best Practices

### 1. Consistent User Identification
Always use meaningful user IDs in the x-user-id header:
```bash
# Good: Identifies specific user
-H "x-user-id: inspector-smith"

# Bad: Generic or missing
-H "x-user-id: user"
```

### 2. Provide Meaningful Notes
```bash
# Good: Descriptive notes
{
  "notes": "Torque reading: 45 Nm. Within specification (40-50 Nm). Tool calibration: 2024-01-10."
}

# Bad: Vague notes
{
  "notes": "OK"
}
```

### 3. Use Reason Field for Auditing
```bash
# Good: Clear reason for change
{
  "reason": "Re-inspection required per ECN-2024-001"
}

# Bad: Missing reason for significant changes
{
  "reason": ""
}
```

### 4. Handle Document Flags Promptly
```javascript
// Check for document regeneration needs regularly
setInterval(async () => {
  const itps = await getAllActiveITPs();
  for (const itp of itps) {
    if (itp.documentRegenerationRequired) {
      await regenerateDocumentsForITP(itp);
    }
  }
}, 60000); // Check every minute
```

### 5. Archive Completed ITPs
```javascript
// Move completed ITPs to long-term storage
async function archiveCompletedITPs() {
  const itps = await getAllITPs();
  
  for (const itp of itps) {
    if (isComplete(itp) && olderThan30Days(itp)) {
      await archiveSystem.store(itp);
      // Keep reference in main system
    }
  }
}
```
