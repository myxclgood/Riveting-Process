import request from 'supertest';
import { Express } from 'express';
import { createApp } from '../app';
import { ProcessStep } from '../domain/entities/ProcessStep';

describe('API Integration Tests', () => {
  let app: Express;

  beforeEach(() => {
    app = createApp();
  });

  describe('Process Card CRUD', () => {
    it('should create a new process card with initial version', async () => {
      const response = await request(app)
        .post('/api/process-cards')
        .send({
          name: 'Test Card',
          description: 'Test Description'
        })
        .expect(201);

      expect(response.body.card).toBeDefined();
      expect(response.body.version).toBeDefined();
      expect(response.body.card.name).toBe('Test Card');
      expect(response.body.version.versionNumber).toBe(1);
      expect(response.body.version.state).toBe('DRAFT');
    });

    it('should get a process card by id', async () => {
      const createResponse = await request(app)
        .post('/api/process-cards')
        .send({
          name: 'Test Card',
          description: 'Test Description'
        });

      const cardId = createResponse.body.card.id;

      const response = await request(app)
        .get(`/api/process-cards/${cardId}`)
        .expect(200);

      expect(response.body.id).toBe(cardId);
      expect(response.body.name).toBe('Test Card');
    });

    it('should return 404 for non-existent card', async () => {
      await request(app)
        .get('/api/process-cards/non-existent-id')
        .expect(404);
    });
  });

  describe('Version Lifecycle', () => {
    it('should create and publish a version', async () => {
      const createResponse = await request(app)
        .post('/api/process-cards')
        .send({
          name: 'Test Card',
          description: 'Test Description'
        });

      const versionId = createResponse.body.version.id;

      const steps: ProcessStep[] = [{
        id: 'step1',
        name: 'Step 1',
        description: 'Description 1',
        order: 1,
        parameters: []
      }];

      await request(app)
        .put(`/api/versions/${versionId}`)
        .send({ steps })
        .expect(200);

      const publishResponse = await request(app)
        .post(`/api/versions/${versionId}/publish`)
        .expect(200);

      expect(publishResponse.body.state).toBe('PUBLISHED');
      expect(publishResponse.body.publishedAt).toBeDefined();
    });

    it('should not allow editing published versions', async () => {
      const createResponse = await request(app)
        .post('/api/process-cards')
        .send({
          name: 'Test Card',
          description: 'Test Description'
        });

      const versionId = createResponse.body.version.id;

      const steps: ProcessStep[] = [{
        id: 'step1',
        name: 'Step 1',
        description: 'Description 1',
        order: 1,
        parameters: []
      }];

      await request(app)
        .put(`/api/versions/${versionId}`)
        .send({ steps });

      await request(app)
        .post(`/api/versions/${versionId}/publish`);

      const updateResponse = await request(app)
        .put(`/api/versions/${versionId}`)
        .send({ name: 'New Name' })
        .expect(400);

      expect(updateResponse.body.error).toContain('only DRAFT versions can be edited');
    });

    it('should create new draft version after publishing', async () => {
      const createResponse = await request(app)
        .post('/api/process-cards')
        .send({
          name: 'Test Card',
          description: 'Test Description'
        });

      const cardId = createResponse.body.card.id;
      const versionId = createResponse.body.version.id;

      const steps: ProcessStep[] = [{
        id: 'step1',
        name: 'Step 1',
        description: 'Description 1',
        order: 1,
        parameters: []
      }];

      await request(app)
        .put(`/api/versions/${versionId}`)
        .send({ steps });

      await request(app)
        .post(`/api/versions/${versionId}/publish`);

      const newVersionResponse = await request(app)
        .post(`/api/cards/${cardId}/versions`)
        .expect(201);

      expect(newVersionResponse.body.versionNumber).toBe(2);
      expect(newVersionResponse.body.state).toBe('DRAFT');
      expect(newVersionResponse.body.steps).toEqual(steps);
    });

    it('should not allow multiple draft versions', async () => {
      const createResponse = await request(app)
        .post('/api/process-cards')
        .send({
          name: 'Test Card',
          description: 'Test Description'
        });

      const cardId = createResponse.body.card.id;

      const response = await request(app)
        .post(`/api/cards/${cardId}/versions`)
        .expect(400);

      expect(response.body.error).toContain('draft version already exists');
    });

    it('should rollback a version', async () => {
      const createResponse = await request(app)
        .post('/api/process-cards')
        .send({
          name: 'Test Card',
          description: 'Test Description'
        });

      const versionId = createResponse.body.version.id;

      const rollbackResponse = await request(app)
        .post(`/api/versions/${versionId}/rollback`)
        .expect(200);

      expect(rollbackResponse.body.state).toBe('ARCHIVED');
    });
  });

  describe('Version History', () => {
    it('should retrieve version history', async () => {
      const createResponse = await request(app)
        .post('/api/process-cards')
        .send({
          name: 'Test Card',
          description: 'Test Description'
        });

      const cardId = createResponse.body.card.id;
      const versionId = createResponse.body.version.id;

      const steps: ProcessStep[] = [{
        id: 'step1',
        name: 'Step 1',
        description: 'Description 1',
        order: 1,
        parameters: []
      }];

      await request(app)
        .put(`/api/versions/${versionId}`)
        .send({ steps });

      await request(app)
        .post(`/api/versions/${versionId}/publish`);

      await request(app)
        .post(`/api/cards/${cardId}/versions`);

      const historyResponse = await request(app)
        .get(`/api/cards/${cardId}/versions`)
        .expect(200);

      expect(historyResponse.body).toHaveLength(2);
      expect(historyResponse.body[0].versionNumber).toBe(2);
      expect(historyResponse.body[1].versionNumber).toBe(1);
    });
  });

  describe('Version Diff', () => {
    it('should generate diff between two versions', async () => {
      const createResponse = await request(app)
        .post('/api/process-cards')
        .send({
          name: 'Test Card',
          description: 'Test Description'
        });

      const cardId = createResponse.body.card.id;
      const v1Id = createResponse.body.version.id;

      const steps1: ProcessStep[] = [{
        id: 'step1',
        name: 'Step 1',
        description: 'Description 1',
        order: 1,
        parameters: []
      }];

      await request(app)
        .put(`/api/versions/${v1Id}`)
        .send({ steps: steps1 });

      await request(app)
        .post(`/api/versions/${v1Id}/publish`);

      const v2Response = await request(app)
        .post(`/api/cards/${cardId}/versions`);

      const v2Id = v2Response.body.id;

      const steps2: ProcessStep[] = [
        {
          id: 'step1',
          name: 'Updated Step 1',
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

      await request(app)
        .put(`/api/versions/${v2Id}`)
        .send({ steps: steps2 });

      const diffResponse = await request(app)
        .get(`/api/versions/${v1Id}/diff/${v2Id}`)
        .expect(200);

      expect(diffResponse.body.fromVersionNumber).toBe(1);
      expect(diffResponse.body.toVersionNumber).toBe(2);
      expect(diffResponse.body.summary).toBeDefined();
      expect(diffResponse.body.summary.stepsAdded).toBe(1);
      expect(diffResponse.body.summary.stepsModified).toBeGreaterThan(0);
    });

    it('should return error when comparing versions from different cards', async () => {
      const card1Response = await request(app)
        .post('/api/process-cards')
        .send({
          name: 'Card 1',
          description: 'Description 1'
        });

      const card2Response = await request(app)
        .post('/api/process-cards')
        .send({
          name: 'Card 2',
          description: 'Description 2'
        });

      const v1Id = card1Response.body.version.id;
      const v2Id = card2Response.body.version.id;

      const diffResponse = await request(app)
        .get(`/api/versions/${v1Id}/diff/${v2Id}`)
        .expect(400);

      expect(diffResponse.body.error).toContain('different cards');
    });
  });

  describe('Version Publishing Rules', () => {
    it('should not publish version without steps', async () => {
      const createResponse = await request(app)
        .post('/api/process-cards')
        .send({
          name: 'Test Card',
          description: 'Test Description'
        });

      const versionId = createResponse.body.version.id;

      const publishResponse = await request(app)
        .post(`/api/versions/${versionId}/publish`)
        .expect(400);

      expect(publishResponse.body.error).toContain('at least one step is required');
    });

    it('should not publish version without name', async () => {
      const createResponse = await request(app)
        .post('/api/process-cards')
        .send({
          name: 'Test Card',
          description: 'Test Description'
        });

      const versionId = createResponse.body.version.id;

      const steps: ProcessStep[] = [{
        id: 'step1',
        name: 'Step 1',
        description: 'Description 1',
        order: 1,
        parameters: []
      }];

      await request(app)
        .put(`/api/versions/${versionId}`)
        .send({ name: '', steps });

      const publishResponse = await request(app)
        .post(`/api/versions/${versionId}/publish`)
        .expect(400);

      expect(publishResponse.body.error).toContain('name is required');
    });
  });

  describe('Health Check', () => {
    it('should return health status', async () => {
      const response = await request(app)
        .get('/health')
        .expect(200);

      expect(response.body.status).toBe('ok');
    });
  });
});
