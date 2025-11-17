import { ItpService } from './ItpService';
import { InMemoryItpPlanRepository } from '../../infrastructure/repositories/InMemoryItpPlanRepository';
import { InMemoryItpAuditLogRepository } from '../../infrastructure/repositories/InMemoryItpAuditLogRepository';
import { ProcessCardVersion } from '../entities/ProcessCardVersion';
import { VersionState } from '../entities/VersionState';
import { ItpCheckpointStatus } from '../entities/ItpCheckpointStatus';

describe('ItpService', () => {
  let itpService: ItpService;
  let itpPlanRepository: InMemoryItpPlanRepository;
  let itpAuditLogRepository: InMemoryItpAuditLogRepository;

  beforeEach(() => {
    itpPlanRepository = new InMemoryItpPlanRepository();
    itpAuditLogRepository = new InMemoryItpAuditLogRepository();
    itpService = new ItpService(itpPlanRepository, itpAuditLogRepository);
  });

  afterEach(() => {
    itpPlanRepository.clear();
    itpAuditLogRepository.clear();
  });

  const createMockVersion = (): ProcessCardVersion => ({
    id: 'version-1',
    cardId: 'card-1',
    versionNumber: 1,
    state: VersionState.PUBLISHED,
    name: 'Test Process',
    description: 'Test Description',
    steps: [
      {
        id: 'step-1',
        name: 'Step 1',
        description: 'First step',
        order: 1,
        parameters: [
          {
            id: 'param-1',
            name: 'Param 1',
            type: 'string',
            required: true
          }
        ]
      },
      {
        id: 'step-2',
        name: 'Step 2',
        description: 'Second step',
        order: 2,
        parameters: []
      }
    ],
    createdAt: new Date(),
    updatedAt: new Date(),
    createdBy: 'user-1'
  });

  describe('generateItpFromVersion', () => {
    it('should generate ITP plan from published version', async () => {
      const version = createMockVersion();
      const itpPlan = await itpService.generateItpFromVersion(version, 'user-1');

      expect(itpPlan).toBeDefined();
      expect(itpPlan.cardId).toBe(version.cardId);
      expect(itpPlan.versionId).toBe(version.id);
      expect(itpPlan.versionNumber).toBe(version.versionNumber);
      expect(itpPlan.name).toBe('ITP - Test Process (v1)');
      expect(itpPlan.checkpoints).toHaveLength(2);
      expect(itpPlan.createdBy).toBe('user-1');
      expect(itpPlan.documentRegenerationRequired).toBe(false);
    });

    it('should create checkpoints for all steps', async () => {
      const version = createMockVersion();
      const itpPlan = await itpService.generateItpFromVersion(version, 'user-1');

      expect(itpPlan.checkpoints[0].stepId).toBe('step-1');
      expect(itpPlan.checkpoints[0].stepName).toBe('Step 1');
      expect(itpPlan.checkpoints[0].stepOrder).toBe(1);
      expect(itpPlan.checkpoints[0].status).toBe(ItpCheckpointStatus.PENDING);
      expect(itpPlan.checkpoints[0].requiresDocument).toBe(true);
      
      expect(itpPlan.checkpoints[1].stepId).toBe('step-2');
      expect(itpPlan.checkpoints[1].stepName).toBe('Step 2');
      expect(itpPlan.checkpoints[1].stepOrder).toBe(2);
      expect(itpPlan.checkpoints[1].status).toBe(ItpCheckpointStatus.PENDING);
      expect(itpPlan.checkpoints[1].requiresDocument).toBe(false);
    });

    it('should throw error if ITP already exists for version', async () => {
      const version = createMockVersion();
      await itpService.generateItpFromVersion(version, 'user-1');

      await expect(
        itpService.generateItpFromVersion(version, 'user-1')
      ).rejects.toThrow('ITP plan already exists for version');
    });

    it('should create audit log entry', async () => {
      const version = createMockVersion();
      const itpPlan = await itpService.generateItpFromVersion(version, 'user-1');

      const logs = await itpService.getItpHistory(itpPlan.id);
      expect(logs).toHaveLength(1);
      expect(logs[0].action).toBe('ITP_CREATED');
      expect(logs[0].performedBy).toBe('user-1');
    });
  });

  describe('getItpPlan', () => {
    it('should retrieve ITP plan by ID', async () => {
      const version = createMockVersion();
      const created = await itpService.generateItpFromVersion(version, 'user-1');

      const retrieved = await itpService.getItpPlan(created.id);
      expect(retrieved).toBeDefined();
      expect(retrieved?.id).toBe(created.id);
    });

    it('should return null if ITP plan not found', async () => {
      const result = await itpService.getItpPlan('non-existent');
      expect(result).toBeNull();
    });
  });

  describe('getItpPlansByCardId', () => {
    it('should retrieve all ITP plans for a card', async () => {
      const version1 = createMockVersion();
      const version2 = { ...createMockVersion(), id: 'version-2', versionNumber: 2 };

      await itpService.generateItpFromVersion(version1, 'user-1');
      await itpService.generateItpFromVersion(version2, 'user-1');

      const plans = await itpService.getItpPlansByCardId('card-1');
      expect(plans).toHaveLength(2);
      expect(plans[0].versionNumber).toBe(2);
      expect(plans[1].versionNumber).toBe(1);
    });

    it('should return empty array if no plans found', async () => {
      const plans = await itpService.getItpPlansByCardId('non-existent');
      expect(plans).toHaveLength(0);
    });
  });

  describe('getItpPlanByVersionId', () => {
    it('should retrieve ITP plan by version ID', async () => {
      const version = createMockVersion();
      await itpService.generateItpFromVersion(version, 'user-1');

      const retrieved = await itpService.getItpPlanByVersionId(version.id);
      expect(retrieved).toBeDefined();
      expect(retrieved?.versionId).toBe(version.id);
    });

    it('should return null if ITP plan not found for version', async () => {
      const result = await itpService.getItpPlanByVersionId('non-existent');
      expect(result).toBeNull();
    });
  });

  describe('updateCheckpoint', () => {
    it('should update checkpoint status', async () => {
      const version = createMockVersion();
      const itpPlan = await itpService.generateItpFromVersion(version, 'user-1');
      const checkpointId = itpPlan.checkpoints[0].id;

      const updated = await itpService.updateCheckpoint(
        itpPlan.id,
        checkpointId,
        { status: ItpCheckpointStatus.PASSED },
        'user-2'
      );

      expect(updated.checkpoints[0].status).toBe(ItpCheckpointStatus.PASSED);
      expect(updated.checkpoints[0].inspectedAt).toBeDefined();
      expect(updated.lastModifiedBy).toBe('user-2');
    });

    it('should update checkpoint notes', async () => {
      const version = createMockVersion();
      const itpPlan = await itpService.generateItpFromVersion(version, 'user-1');
      const checkpointId = itpPlan.checkpoints[0].id;

      const updated = await itpService.updateCheckpoint(
        itpPlan.id,
        checkpointId,
        { notes: 'Test notes' },
        'user-1'
      );

      expect(updated.checkpoints[0].notes).toBe('Test notes');
    });

    it('should update inspectedBy field', async () => {
      const version = createMockVersion();
      const itpPlan = await itpService.generateItpFromVersion(version, 'user-1');
      const checkpointId = itpPlan.checkpoints[0].id;

      const updated = await itpService.updateCheckpoint(
        itpPlan.id,
        checkpointId,
        { inspectedBy: 'inspector-1' },
        'user-1'
      );

      expect(updated.checkpoints[0].inspectedBy).toBe('inspector-1');
    });

    it('should set document regeneration flag when checkpoint with document is updated', async () => {
      const version = createMockVersion();
      const itpPlan = await itpService.generateItpFromVersion(version, 'user-1');
      const checkpointId = itpPlan.checkpoints[0].id;

      const updated = await itpService.updateCheckpoint(
        itpPlan.id,
        checkpointId,
        { status: ItpCheckpointStatus.PASSED },
        'user-1'
      );

      expect(updated.checkpoints[0].documentRegenerationNeeded).toBe(true);
      expect(updated.documentRegenerationRequired).toBe(true);
    });

    it('should throw error if ITP plan not found', async () => {
      await expect(
        itpService.updateCheckpoint('non-existent', 'checkpoint-1', { status: ItpCheckpointStatus.PASSED }, 'user-1')
      ).rejects.toThrow('ITP plan with id non-existent not found');
    });

    it('should throw error if checkpoint not found', async () => {
      const version = createMockVersion();
      const itpPlan = await itpService.generateItpFromVersion(version, 'user-1');

      await expect(
        itpService.updateCheckpoint(itpPlan.id, 'non-existent', { status: ItpCheckpointStatus.PASSED }, 'user-1')
      ).rejects.toThrow('Checkpoint with id non-existent not found');
    });

    it('should create audit log for checkpoint update', async () => {
      const version = createMockVersion();
      const itpPlan = await itpService.generateItpFromVersion(version, 'user-1');
      const checkpointId = itpPlan.checkpoints[0].id;

      await itpService.updateCheckpoint(
        itpPlan.id,
        checkpointId,
        { status: ItpCheckpointStatus.PASSED },
        'user-2',
        'Test reason'
      );

      const logs = await itpService.getItpHistory(itpPlan.id);
      expect(logs).toHaveLength(2);
      const checkpointLog = logs.find(log => log.action === 'CHECKPOINT_UPDATED');
      expect(checkpointLog).toBeDefined();
      expect(checkpointLog?.checkpointId).toBe(checkpointId);
      expect(checkpointLog?.performedBy).toBe('user-2');
      expect(checkpointLog?.reason).toBe('Test reason');
    });
  });

  describe('updateMultipleCheckpoints', () => {
    it('should update multiple checkpoints', async () => {
      const version = createMockVersion();
      const itpPlan = await itpService.generateItpFromVersion(version, 'user-1');

      const updates = [
        {
          checkpointId: itpPlan.checkpoints[0].id,
          status: ItpCheckpointStatus.PASSED,
          notes: 'Step 1 passed'
        },
        {
          checkpointId: itpPlan.checkpoints[1].id,
          status: ItpCheckpointStatus.FAILED,
          notes: 'Step 2 failed'
        }
      ];

      const updated = await itpService.updateMultipleCheckpoints(
        itpPlan.id,
        updates,
        'user-2'
      );

      expect(updated.checkpoints[0].status).toBe(ItpCheckpointStatus.PASSED);
      expect(updated.checkpoints[0].notes).toBe('Step 1 passed');
      expect(updated.checkpoints[1].status).toBe(ItpCheckpointStatus.FAILED);
      expect(updated.checkpoints[1].notes).toBe('Step 2 failed');
    });

    it('should create audit log for each checkpoint update', async () => {
      const version = createMockVersion();
      const itpPlan = await itpService.generateItpFromVersion(version, 'user-1');

      const updates = [
        { checkpointId: itpPlan.checkpoints[0].id, status: ItpCheckpointStatus.PASSED },
        { checkpointId: itpPlan.checkpoints[1].id, status: ItpCheckpointStatus.FAILED }
      ];

      await itpService.updateMultipleCheckpoints(itpPlan.id, updates, 'user-2');

      const logs = await itpService.getItpHistory(itpPlan.id);
      expect(logs.length).toBeGreaterThanOrEqual(2);
      const updateLogs = logs.filter(log => log.action === 'CHECKPOINT_UPDATED');
      expect(updateLogs).toHaveLength(2);
    });
  });

  describe('clearDocumentRegenerationFlag', () => {
    it('should clear document regeneration flag for checkpoint', async () => {
      const version = createMockVersion();
      const itpPlan = await itpService.generateItpFromVersion(version, 'user-1');
      const checkpointId = itpPlan.checkpoints[0].id;

      await itpService.updateCheckpoint(
        itpPlan.id,
        checkpointId,
        { status: ItpCheckpointStatus.PASSED },
        'user-1'
      );

      const updated = await itpService.clearDocumentRegenerationFlag(
        itpPlan.id,
        checkpointId,
        'user-1'
      );

      expect(updated.checkpoints[0].documentRegenerationNeeded).toBe(false);
      expect(updated.documentRegenerationRequired).toBe(false);
    });

    it('should keep documentRegenerationRequired true if other checkpoints need regeneration', async () => {
      const version = createMockVersion();
      const itpPlan = await itpService.generateItpFromVersion(version, 'user-1');
      const checkpoint1Id = itpPlan.checkpoints[0].id;
      const checkpoint2Id = itpPlan.checkpoints[1].id;

      await itpService.updateCheckpoint(
        itpPlan.id,
        checkpoint1Id,
        { status: ItpCheckpointStatus.PASSED },
        'user-1'
      );

      itpPlan.checkpoints[1].requiresDocument = true;
      await itpPlan; 

      await itpService.updateCheckpoint(
        itpPlan.id,
        checkpoint2Id,
        { status: ItpCheckpointStatus.PASSED },
        'user-1'
      );

      const updated = await itpService.clearDocumentRegenerationFlag(
        itpPlan.id,
        checkpoint1Id,
        'user-1'
      );

      expect(updated.checkpoints[0].documentRegenerationNeeded).toBe(false);
      expect(updated.documentRegenerationRequired).toBe(true);
    });

    it('should create audit log', async () => {
      const version = createMockVersion();
      const itpPlan = await itpService.generateItpFromVersion(version, 'user-1');
      const checkpointId = itpPlan.checkpoints[0].id;

      await itpService.updateCheckpoint(
        itpPlan.id,
        checkpointId,
        { status: ItpCheckpointStatus.PASSED },
        'user-1'
      );

      await itpService.clearDocumentRegenerationFlag(itpPlan.id, checkpointId, 'user-1');

      const logs = await itpService.getItpHistory(itpPlan.id);
      const clearLogs = logs.filter(log => log.action === 'DOCUMENT_REGENERATION_FLAG_CLEARED');
      expect(clearLogs).toHaveLength(1);
      expect(clearLogs[0].checkpointId).toBe(checkpointId);
    });
  });

  describe('getItpHistory', () => {
    it('should retrieve audit history for ITP plan', async () => {
      const version = createMockVersion();
      const itpPlan = await itpService.generateItpFromVersion(version, 'user-1');
      const checkpointId = itpPlan.checkpoints[0].id;

      await itpService.updateCheckpoint(
        itpPlan.id,
        checkpointId,
        { status: ItpCheckpointStatus.PASSED },
        'user-1'
      );

      const history = await itpService.getItpHistory(itpPlan.id);
      expect(history).toHaveLength(2);
      const actions = history.map(h => h.action).sort();
      expect(actions).toEqual(['CHECKPOINT_UPDATED', 'ITP_CREATED']);
    });

    it('should return empty array if no history found', async () => {
      const history = await itpService.getItpHistory('non-existent');
      expect(history).toHaveLength(0);
    });
  });
});
