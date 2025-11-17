import { DiffService } from './DiffService';
import { VersionService } from './VersionService';
import { ProcessCardService } from './ProcessCardService';
import { InMemoryVersionRepository } from '../../infrastructure/repositories/InMemoryVersionRepository';
import { InMemoryProcessCardRepository } from '../../infrastructure/repositories/InMemoryProcessCardRepository';
import { InMemoryAuditLogRepository } from '../../infrastructure/repositories/InMemoryAuditLogRepository';
import { ProcessStep } from '../entities/ProcessStep';
import { ProcessParameter } from '../entities/ProcessParameter';

describe('DiffService', () => {
  let diffService: DiffService;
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
    diffService = new DiffService(versionRepository);
  });

  afterEach(() => {
    cardRepository.clear();
    versionRepository.clear();
    auditLogRepository.clear();
  });

  describe('generateDiff', () => {
    it('should detect changes in card metadata', async () => {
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

      const v2 = await versionService.createNewVersion(card.id, 'user1');
      await versionService.updateVersion(v2.id, { 
        name: 'Updated Card Name',
        description: 'Updated Description'
      }, 'user1');

      const diff = await diffService.generateDiff(v1.id, v2.id);

      expect(diff.cardDiffs).toHaveLength(2);
      expect(diff.cardDiffs).toContainEqual({
        field: 'name',
        oldValue: 'Test Card',
        newValue: 'Updated Card Name'
      });
      expect(diff.cardDiffs).toContainEqual({
        field: 'description',
        oldValue: 'Test Description',
        newValue: 'Updated Description'
      });
    });

    it('should detect added steps', async () => {
      const card = await cardService.createCard('Test Card', 'Test Description', 'user1');
      const v1 = await versionService.createInitialVersion(card, 'user1');

      const steps1: ProcessStep[] = [{
        id: 'step1',
        name: 'Step 1',
        description: 'Description 1',
        order: 1,
        parameters: []
      }];

      await versionService.updateVersion(v1.id, { steps: steps1 }, 'user1');
      await versionService.publishVersion(v1.id, 'user1');

      const v2 = await versionService.createNewVersion(card.id, 'user1');
      const steps2: ProcessStep[] = [
        ...steps1,
        {
          id: 'step2',
          name: 'Step 2',
          description: 'Description 2',
          order: 2,
          parameters: []
        }
      ];

      await versionService.updateVersion(v2.id, { steps: steps2 }, 'user1');

      const diff = await diffService.generateDiff(v1.id, v2.id);

      expect(diff.summary.stepsAdded).toBe(1);
      expect(diff.stepDiffs).toContainEqual({
        stepId: 'step2',
        changeType: 'added',
        newValue: expect.any(Object)
      });
    });

    it('should detect removed steps', async () => {
      const card = await cardService.createCard('Test Card', 'Test Description', 'user1');
      const v1 = await versionService.createInitialVersion(card, 'user1');

      const steps1: ProcessStep[] = [
        {
          id: 'step1',
          name: 'Step 1',
          description: 'Description 1',
          order: 1,
          parameters: []
        },
        {
          id: 'step2',
          name: 'Step 2',
          description: 'Description 2',
          order: 2,
          parameters: []
        }
      ];

      await versionService.updateVersion(v1.id, { steps: steps1 }, 'user1');
      await versionService.publishVersion(v1.id, 'user1');

      const v2 = await versionService.createNewVersion(card.id, 'user1');
      const steps2: ProcessStep[] = [steps1[0]];

      await versionService.updateVersion(v2.id, { steps: steps2 }, 'user1');

      const diff = await diffService.generateDiff(v1.id, v2.id);

      expect(diff.summary.stepsRemoved).toBe(1);
      expect(diff.stepDiffs).toContainEqual({
        stepId: 'step2',
        changeType: 'removed',
        oldValue: expect.any(Object)
      });
    });

    it('should detect modified steps', async () => {
      const card = await cardService.createCard('Test Card', 'Test Description', 'user1');
      const v1 = await versionService.createInitialVersion(card, 'user1');

      const steps1: ProcessStep[] = [{
        id: 'step1',
        name: 'Step 1',
        description: 'Description 1',
        order: 1,
        parameters: []
      }];

      await versionService.updateVersion(v1.id, { steps: steps1 }, 'user1');
      await versionService.publishVersion(v1.id, 'user1');

      const v2 = await versionService.createNewVersion(card.id, 'user1');
      const steps2: ProcessStep[] = [{
        id: 'step1',
        name: 'Updated Step 1',
        description: 'Updated Description 1',
        order: 1,
        parameters: []
      }];

      await versionService.updateVersion(v2.id, { steps: steps2 }, 'user1');

      const diff = await diffService.generateDiff(v1.id, v2.id);

      expect(diff.summary.stepsModified).toBeGreaterThan(0);
      const stepDiff = diff.stepDiffs.find(d => d.stepId === 'step1');
      expect(stepDiff).toBeDefined();
      expect(stepDiff?.changeType).toBe('modified');
    });

    it('should detect parameter changes', async () => {
      const card = await cardService.createCard('Test Card', 'Test Description', 'user1');
      const v1 = await versionService.createInitialVersion(card, 'user1');

      const param1: ProcessParameter = {
        id: 'param1',
        name: 'Parameter 1',
        type: 'string',
        required: true
      };

      const steps1: ProcessStep[] = [{
        id: 'step1',
        name: 'Step 1',
        description: 'Description 1',
        order: 1,
        parameters: [param1]
      }];

      await versionService.updateVersion(v1.id, { steps: steps1 }, 'user1');
      await versionService.publishVersion(v1.id, 'user1');

      const v2 = await versionService.createNewVersion(card.id, 'user1');
      const param2: ProcessParameter = {
        id: 'param1',
        name: 'Updated Parameter 1',
        type: 'number',
        required: false
      };

      const steps2: ProcessStep[] = [{
        id: 'step1',
        name: 'Step 1',
        description: 'Description 1',
        order: 1,
        parameters: [param2]
      }];

      await versionService.updateVersion(v2.id, { steps: steps2 }, 'user1');

      const diff = await diffService.generateDiff(v1.id, v2.id);

      expect(diff.summary.parametersChanged).toBeGreaterThan(0);
      const stepDiff = diff.stepDiffs.find(d => d.stepId === 'step1');
      expect(stepDiff?.parameterDiffs).toBeDefined();
      expect(stepDiff?.parameterDiffs?.length).toBeGreaterThan(0);
    });

    it('should detect added parameters', async () => {
      const card = await cardService.createCard('Test Card', 'Test Description', 'user1');
      const v1 = await versionService.createInitialVersion(card, 'user1');

      const steps1: ProcessStep[] = [{
        id: 'step1',
        name: 'Step 1',
        description: 'Description 1',
        order: 1,
        parameters: []
      }];

      await versionService.updateVersion(v1.id, { steps: steps1 }, 'user1');
      await versionService.publishVersion(v1.id, 'user1');

      const v2 = await versionService.createNewVersion(card.id, 'user1');
      const param: ProcessParameter = {
        id: 'param1',
        name: 'Parameter 1',
        type: 'string',
        required: true
      };

      const steps2: ProcessStep[] = [{
        id: 'step1',
        name: 'Step 1',
        description: 'Description 1',
        order: 1,
        parameters: [param]
      }];

      await versionService.updateVersion(v2.id, { steps: steps2 }, 'user1');

      const diff = await diffService.generateDiff(v1.id, v2.id);

      const stepDiff = diff.stepDiffs.find(d => d.stepId === 'step1');
      const addedParam = stepDiff?.parameterDiffs?.find(p => p.field === 'added');
      expect(addedParam).toBeDefined();
    });

    it('should detect removed parameters', async () => {
      const card = await cardService.createCard('Test Card', 'Test Description', 'user1');
      const v1 = await versionService.createInitialVersion(card, 'user1');

      const param: ProcessParameter = {
        id: 'param1',
        name: 'Parameter 1',
        type: 'string',
        required: true
      };

      const steps1: ProcessStep[] = [{
        id: 'step1',
        name: 'Step 1',
        description: 'Description 1',
        order: 1,
        parameters: [param]
      }];

      await versionService.updateVersion(v1.id, { steps: steps1 }, 'user1');
      await versionService.publishVersion(v1.id, 'user1');

      const v2 = await versionService.createNewVersion(card.id, 'user1');
      const steps2: ProcessStep[] = [{
        id: 'step1',
        name: 'Step 1',
        description: 'Description 1',
        order: 1,
        parameters: []
      }];

      await versionService.updateVersion(v2.id, { steps: steps2 }, 'user1');

      const diff = await diffService.generateDiff(v1.id, v2.id);

      const stepDiff = diff.stepDiffs.find(d => d.stepId === 'step1');
      const removedParam = stepDiff?.parameterDiffs?.find(p => p.field === 'removed');
      expect(removedParam).toBeDefined();
    });

    it('should throw error when comparing versions from different cards', async () => {
      const card1 = await cardService.createCard('Card 1', 'Description 1', 'user1');
      const card2 = await cardService.createCard('Card 2', 'Description 2', 'user1');
      
      const v1 = await versionService.createInitialVersion(card1, 'user1');
      const v2 = await versionService.createInitialVersion(card2, 'user1');

      await expect(diffService.generateDiff(v1.id, v2.id))
        .rejects.toThrow('Cannot compare versions from different cards');
    });

    it('should provide comprehensive diff summary', async () => {
      const card = await cardService.createCard('Test Card', 'Test Description', 'user1');
      const v1 = await versionService.createInitialVersion(card, 'user1');

      const steps1: ProcessStep[] = [
        {
          id: 'step1',
          name: 'Step 1',
          description: 'Description 1',
          order: 1,
          parameters: [{
            id: 'param1',
            name: 'Param 1',
            type: 'string',
            required: true
          }]
        },
        {
          id: 'step2',
          name: 'Step 2',
          description: 'Description 2',
          order: 2,
          parameters: []
        }
      ];

      await versionService.updateVersion(v1.id, { steps: steps1 }, 'user1');
      await versionService.publishVersion(v1.id, 'user1');

      const v2 = await versionService.createNewVersion(card.id, 'user1');
      const steps2: ProcessStep[] = [
        {
          id: 'step1',
          name: 'Updated Step 1',
          description: 'Description 1',
          order: 1,
          parameters: [{
            id: 'param1',
            name: 'Updated Param 1',
            type: 'string',
            required: true
          }]
        },
        {
          id: 'step3',
          name: 'Step 3',
          description: 'Description 3',
          order: 3,
          parameters: []
        }
      ];

      await versionService.updateVersion(v2.id, { steps: steps2 }, 'user1');

      const diff = await diffService.generateDiff(v1.id, v2.id);

      expect(diff.summary.stepsAdded).toBe(1);
      expect(diff.summary.stepsRemoved).toBe(1);
      expect(diff.summary.stepsModified).toBeGreaterThan(0);
      expect(diff.fromVersionNumber).toBe(1);
      expect(diff.toVersionNumber).toBe(2);
    });
  });
});
