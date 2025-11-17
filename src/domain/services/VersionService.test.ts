import { VersionService } from './VersionService';
import { ProcessCardService } from './ProcessCardService';
import { InMemoryVersionRepository } from '../../infrastructure/repositories/InMemoryVersionRepository';
import { InMemoryProcessCardRepository } from '../../infrastructure/repositories/InMemoryProcessCardRepository';
import { InMemoryAuditLogRepository } from '../../infrastructure/repositories/InMemoryAuditLogRepository';
import { VersionState } from '../entities/VersionState';
import { ProcessStep } from '../entities/ProcessStep';

describe('VersionService', () => {
  let versionService: VersionService;
  let cardService: ProcessCardService;
  let versionRepository: InMemoryVersionRepository;
  let cardRepository: InMemoryProcessCardRepository;
  let auditLogRepository: InMemoryAuditLogRepository;

  beforeEach(() => {
    cardRepository = new InMemoryProcessCardRepository();
    versionRepository = new InMemoryVersionRepository();
    auditLogRepository = new InMemoryAuditLogRepository();
    versionService = new VersionService(versionRepository, cardRepository, auditLogRepository);
    cardService = new ProcessCardService(cardRepository);
  });

  afterEach(() => {
    cardRepository.clear();
    versionRepository.clear();
    auditLogRepository.clear();
  });

  describe('createInitialVersion', () => {
    it('should create initial draft version for a new card', async () => {
      const card = await cardService.createCard('Test Card', 'Test Description', 'user1');
      const version = await versionService.createInitialVersion(card, 'user1');

      expect(version).toBeDefined();
      expect(version.cardId).toBe(card.id);
      expect(version.versionNumber).toBe(1);
      expect(version.state).toBe(VersionState.DRAFT);
      expect(version.name).toBe(card.name);
      expect(version.description).toBe(card.description);
      expect(version.steps).toEqual([]);
    });

    it('should emit audit event when creating initial version', async () => {
      const card = await cardService.createCard('Test Card', 'Test Description', 'user1');
      const version = await versionService.createInitialVersion(card, 'user1');

      const auditLogs = await auditLogRepository.findByVersionId(version.id);
      expect(auditLogs).toHaveLength(1);
      expect(auditLogs[0].action).toBe('VERSION_CREATED');
      expect(auditLogs[0].toState).toBe(VersionState.DRAFT);
    });
  });

  describe('createNewVersion', () => {
    it('should create a new draft version', async () => {
      const card = await cardService.createCard('Test Card', 'Test Description', 'user1');
      const initialVersion = await versionService.createInitialVersion(card, 'user1');
      
      const steps: ProcessStep[] = [{
        id: 'step1',
        name: 'Step 1',
        description: 'Description 1',
        order: 1,
        parameters: []
      }];

      await versionService.updateVersion(initialVersion.id, { steps }, 'user1');
      await versionService.publishVersion(initialVersion.id, 'user1');

      const newVersion = await versionService.createNewVersion(card.id, 'user1');

      expect(newVersion).toBeDefined();
      expect(newVersion.versionNumber).toBe(2);
      expect(newVersion.state).toBe(VersionState.DRAFT);
    });

    it('should throw error if draft version already exists', async () => {
      const card = await cardService.createCard('Test Card', 'Test Description', 'user1');
      await versionService.createInitialVersion(card, 'user1');

      await expect(versionService.createNewVersion(card.id, 'user1'))
        .rejects.toThrow('Cannot create new version: a draft version already exists');
    });

    it('should copy content from latest published version', async () => {
      const card = await cardService.createCard('Test Card', 'Test Description', 'user1');
      const initialVersion = await versionService.createInitialVersion(card, 'user1');

      const steps: ProcessStep[] = [{
        id: 'step1',
        name: 'Step 1',
        description: 'Description 1',
        order: 1,
        parameters: []
      }];

      await versionService.updateVersion(initialVersion.id, { steps }, 'user1');
      await versionService.publishVersion(initialVersion.id, 'user1');

      const newVersion = await versionService.createNewVersion(card.id, 'user1');

      expect(newVersion.steps).toEqual(steps);
    });
  });

  describe('updateVersion', () => {
    it('should update a draft version', async () => {
      const card = await cardService.createCard('Test Card', 'Test Description', 'user1');
      const version = await versionService.createInitialVersion(card, 'user1');

      const updatedVersion = await versionService.updateVersion(
        version.id,
        { name: 'Updated Name', description: 'Updated Description' },
        'user1'
      );

      expect(updatedVersion.name).toBe('Updated Name');
      expect(updatedVersion.description).toBe('Updated Description');
    });

    it('should throw error when updating non-draft version', async () => {
      const card = await cardService.createCard('Test Card', 'Test Description', 'user1');
      const version = await versionService.createInitialVersion(card, 'user1');
      
      const steps: ProcessStep[] = [{
        id: 'step1',
        name: 'Step 1',
        description: 'Description 1',
        order: 1,
        parameters: []
      }];

      await versionService.updateVersion(version.id, { steps }, 'user1');
      await versionService.publishVersion(version.id, 'user1');

      await expect(versionService.updateVersion(version.id, { name: 'New Name' }, 'user1'))
        .rejects.toThrow('Cannot update version: version is PUBLISHED, only DRAFT versions can be edited');
    });

    it('should preserve immutability of version number and state', async () => {
      const card = await cardService.createCard('Test Card', 'Test Description', 'user1');
      const version = await versionService.createInitialVersion(card, 'user1');

      const updatedVersion = await versionService.updateVersion(
        version.id,
        { versionNumber: 999, state: VersionState.PUBLISHED } as any,
        'user1'
      );

      expect(updatedVersion.versionNumber).toBe(1);
      expect(updatedVersion.state).toBe(VersionState.DRAFT);
    });
  });

  describe('publishVersion', () => {
    it('should publish a draft version', async () => {
      const card = await cardService.createCard('Test Card', 'Test Description', 'user1');
      const version = await versionService.createInitialVersion(card, 'user1');

      const steps: ProcessStep[] = [{
        id: 'step1',
        name: 'Step 1',
        description: 'Description 1',
        order: 1,
        parameters: []
      }];

      await versionService.updateVersion(version.id, { steps }, 'user1');
      const publishedVersion = await versionService.publishVersion(version.id, 'user1');

      expect(publishedVersion.state).toBe(VersionState.PUBLISHED);
      expect(publishedVersion.publishedAt).toBeDefined();
    });

    it('should throw error when publishing non-draft version', async () => {
      const card = await cardService.createCard('Test Card', 'Test Description', 'user1');
      const version = await versionService.createInitialVersion(card, 'user1');

      const steps: ProcessStep[] = [{
        id: 'step1',
        name: 'Step 1',
        description: 'Description 1',
        order: 1,
        parameters: []
      }];

      await versionService.updateVersion(version.id, { steps }, 'user1');
      await versionService.publishVersion(version.id, 'user1');

      await expect(versionService.publishVersion(version.id, 'user1'))
        .rejects.toThrow('Cannot publish version: version is PUBLISHED, only DRAFT versions can be published');
    });

    it('should validate version has required fields before publishing', async () => {
      const card = await cardService.createCard('Test Card', 'Test Description', 'user1');
      const version = await versionService.createInitialVersion(card, 'user1');

      await expect(versionService.publishVersion(version.id, 'user1'))
        .rejects.toThrow('Cannot publish version: at least one step is required');
    });

    it('should update card latestPublishedVersionId', async () => {
      const card = await cardService.createCard('Test Card', 'Test Description', 'user1');
      const version = await versionService.createInitialVersion(card, 'user1');

      const steps: ProcessStep[] = [{
        id: 'step1',
        name: 'Step 1',
        description: 'Description 1',
        order: 1,
        parameters: []
      }];

      await versionService.updateVersion(version.id, { steps }, 'user1');
      await versionService.publishVersion(version.id, 'user1');

      const updatedCard = await cardService.getCard(card.id);
      expect(updatedCard?.latestPublishedVersionId).toBe(version.id);
    });

    it('should emit audit event when publishing', async () => {
      const card = await cardService.createCard('Test Card', 'Test Description', 'user1');
      const version = await versionService.createInitialVersion(card, 'user1');

      const steps: ProcessStep[] = [{
        id: 'step1',
        name: 'Step 1',
        description: 'Description 1',
        order: 1,
        parameters: []
      }];

      await versionService.updateVersion(version.id, { steps }, 'user1');
      await versionService.publishVersion(version.id, 'user1');

      const auditLogs = await auditLogRepository.findByVersionId(version.id);
      const publishLog = auditLogs.find(log => log.action === 'VERSION_PUBLISHED');

      expect(publishLog).toBeDefined();
      expect(publishLog?.fromState).toBe(VersionState.DRAFT);
      expect(publishLog?.toState).toBe(VersionState.PUBLISHED);
    });
  });

  describe('rollbackVersion', () => {
    it('should rollback a version', async () => {
      const card = await cardService.createCard('Test Card', 'Test Description', 'user1');
      const version = await versionService.createInitialVersion(card, 'user1');

      const rolledBack = await versionService.rollbackVersion(version.id, 'user1');

      expect(rolledBack.state).toBe(VersionState.ARCHIVED);
    });

    it('should throw error when rolling back already archived version', async () => {
      const card = await cardService.createCard('Test Card', 'Test Description', 'user1');
      const version = await versionService.createInitialVersion(card, 'user1');

      await versionService.rollbackVersion(version.id, 'user1');

      await expect(versionService.rollbackVersion(version.id, 'user1'))
        .rejects.toThrow('Version is already archived');
    });

    it('should emit audit event when rolling back', async () => {
      const card = await cardService.createCard('Test Card', 'Test Description', 'user1');
      const version = await versionService.createInitialVersion(card, 'user1');

      await versionService.rollbackVersion(version.id, 'user1');

      const auditLogs = await auditLogRepository.findByVersionId(version.id);
      const rollbackLog = auditLogs.find(log => log.action === 'VERSION_ROLLED_BACK');

      expect(rollbackLog).toBeDefined();
      expect(rollbackLog?.toState).toBe(VersionState.ARCHIVED);
    });
  });

  describe('getVersionHistory', () => {
    it('should return all versions for a card sorted by version number', async () => {
      const card = await cardService.createCard('Test Card', 'Test Description', 'user1');
      const v1 = await versionService.createInitialVersion(card, 'user1');

      const steps: ProcessStep[] = [{
        id: 'step1',
        name: 'Step 1',
        description: 'Description 1',
        order: 1,
        parameters: []
      }];

      await versionService.updateVersion(v1.id, { steps }, 'user1');
      await versionService.publishVersion(v1.id, 'user1');

      await versionService.createNewVersion(card.id, 'user1');

      const history = await versionService.getVersionHistory(card.id);

      expect(history).toHaveLength(2);
      expect(history[0].versionNumber).toBe(2);
      expect(history[1].versionNumber).toBe(1);
    });
  });

  describe('version locking', () => {
    it('should not allow editing published versions', async () => {
      const card = await cardService.createCard('Test Card', 'Test Description', 'user1');
      const version = await versionService.createInitialVersion(card, 'user1');

      const steps: ProcessStep[] = [{
        id: 'step1',
        name: 'Step 1',
        description: 'Description 1',
        order: 1,
        parameters: []
      }];

      await versionService.updateVersion(version.id, { steps }, 'user1');
      await versionService.publishVersion(version.id, 'user1');

      await expect(versionService.updateVersion(version.id, { name: 'New Name' }, 'user1'))
        .rejects.toThrow('only DRAFT versions can be edited');
    });

    it('should create immutable snapshots on publish', async () => {
      const card = await cardService.createCard('Test Card', 'Test Description', 'user1');
      const version = await versionService.createInitialVersion(card, 'user1');

      const steps: ProcessStep[] = [{
        id: 'step1',
        name: 'Step 1',
        description: 'Description 1',
        order: 1,
        parameters: []
      }];

      await versionService.updateVersion(version.id, { steps }, 'user1');
      const publishedVersion = await versionService.publishVersion(version.id, 'user1');

      const retrievedVersion = await versionService.getVersion(publishedVersion.id);
      expect(JSON.stringify(retrievedVersion)).toBe(JSON.stringify(publishedVersion));
    });
  });
});
