import request from 'supertest';
import { createApp } from '../app';
import { Express } from 'express';

describe('ITP Integration Tests', () => {
  let app: Express;

  beforeEach(() => {
    app = createApp();
  });

  describe('Auto-generation on version publish', () => {
    it('should auto-generate ITP plan when version is published', async () => {
      const createCardResponse = await request(app)
        .post('/api/process-cards')
        .set('x-user-id', 'user-1')
        .send({
          name: 'Test Process Card',
          description: 'Test Description'
        });

      const cardId = createCardResponse.body.card.id;
      const versionId = createCardResponse.body.version.id;

      await request(app)
        .put(`/api/versions/${versionId}`)
        .set('x-user-id', 'user-1')
        .send({
          name: 'Updated Process',
          description: 'Updated description',
          steps: [
            {
              id: 'step-1',
              name: 'Step 1',
              description: 'First step',
              order: 1,
              parameters: [
                {
                  id: 'param-1',
                  name: 'Temperature',
                  type: 'number',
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
          ]
        });

      await request(app)
        .post(`/api/versions/${versionId}/publish`)
        .set('x-user-id', 'user-1');

      const itpResponse = await request(app)
        .get(`/api/itp/version/${versionId}`)
        .expect(200);

      expect(itpResponse.body).toBeDefined();
      expect(itpResponse.body.versionId).toBe(versionId);
      expect(itpResponse.body.cardId).toBe(cardId);
      expect(itpResponse.body.checkpoints).toHaveLength(2);
      expect(itpResponse.body.checkpoints[0].status).toBe('PENDING');
      expect(itpResponse.body.checkpoints[0].requiresDocument).toBe(true);
      expect(itpResponse.body.checkpoints[1].requiresDocument).toBe(false);
    });

    it('should create ITP with correct step bindings', async () => {
      const createCardResponse = await request(app)
        .post('/api/process-cards')
        .set('x-user-id', 'user-1')
        .send({
          name: 'Process with Steps',
          description: 'Description'
        });

      const versionId = createCardResponse.body.version.id;

      await request(app)
        .put(`/api/versions/${versionId}`)
        .set('x-user-id', 'user-1')
        .send({
          name: 'Process with Steps',
          description: 'Description',
          steps: [
            {
              id: 'step-a',
              name: 'Preparation',
              description: 'Prepare materials',
              order: 1,
              parameters: []
            },
            {
              id: 'step-b',
              name: 'Execution',
              description: 'Execute process',
              order: 2,
              parameters: [
                {
                  id: 'param-1',
                  name: 'Duration',
                  type: 'number',
                  required: true
                }
              ]
            },
            {
              id: 'step-c',
              name: 'Validation',
              description: 'Validate results',
              order: 3,
              parameters: []
            }
          ]
        });

      await request(app)
        .post(`/api/versions/${versionId}/publish`)
        .set('x-user-id', 'user-1');

      const itpResponse = await request(app)
        .get(`/api/itp/version/${versionId}`)
        .expect(200);

      expect(itpResponse.body.checkpoints).toHaveLength(3);
      expect(itpResponse.body.checkpoints[0].stepId).toBe('step-a');
      expect(itpResponse.body.checkpoints[0].stepName).toBe('Preparation');
      expect(itpResponse.body.checkpoints[0].stepOrder).toBe(1);
      expect(itpResponse.body.checkpoints[1].stepId).toBe('step-b');
      expect(itpResponse.body.checkpoints[1].stepName).toBe('Execution');
      expect(itpResponse.body.checkpoints[1].stepOrder).toBe(2);
      expect(itpResponse.body.checkpoints[1].requiresDocument).toBe(true);
      expect(itpResponse.body.checkpoints[2].stepId).toBe('step-c');
      expect(itpResponse.body.checkpoints[2].stepName).toBe('Validation');
      expect(itpResponse.body.checkpoints[2].stepOrder).toBe(3);
    });

    it('should create separate ITP plans for each published version', async () => {
      const createCardResponse = await request(app)
        .post('/api/process-cards')
        .set('x-user-id', 'user-1')
        .send({
          name: 'Multi-Version Card',
          description: 'Test'
        });

      const cardId = createCardResponse.body.card.id;
      const version1Id = createCardResponse.body.version.id;

      await request(app)
        .put(`/api/versions/${version1Id}`)
        .set('x-user-id', 'user-1')
        .send({
          name: 'Version 1',
          description: 'First version',
          steps: [
            {
              id: 'step-1',
              name: 'Step 1',
              description: 'First step',
              order: 1,
              parameters: []
            }
          ]
        });

      await request(app)
        .post(`/api/versions/${version1Id}/publish`)
        .set('x-user-id', 'user-1');

      const createVersion2Response = await request(app)
        .post(`/api/cards/${cardId}/versions`)
        .set('x-user-id', 'user-1');

      const version2Id = createVersion2Response.body.id;

      await request(app)
        .put(`/api/versions/${version2Id}`)
        .set('x-user-id', 'user-1')
        .send({
          name: 'Version 2',
          description: 'Second version',
          steps: [
            {
              id: 'step-1',
              name: 'Step 1',
              description: 'First step',
              order: 1,
              parameters: []
            },
            {
              id: 'step-2',
              name: 'Step 2',
              description: 'Second step',
              order: 2,
              parameters: []
            }
          ]
        });

      await request(app)
        .post(`/api/versions/${version2Id}/publish`)
        .set('x-user-id', 'user-1');

      const itpListResponse = await request(app)
        .get(`/api/itp/card/${cardId}`)
        .expect(200);

      expect(itpListResponse.body).toHaveLength(2);
      expect(itpListResponse.body[0].versionNumber).toBe(2);
      expect(itpListResponse.body[1].versionNumber).toBe(1);
    });
  });

  describe('GET /api/itp/:itpId', () => {
    it('should retrieve ITP plan by ID', async () => {
      const createCardResponse = await request(app)
        .post('/api/process-cards')
        .set('x-user-id', 'user-1')
        .send({
          name: 'Test Card',
          description: 'Test'
        });

      const versionId = createCardResponse.body.version.id;

      await request(app)
        .put(`/api/versions/${versionId}`)
        .set('x-user-id', 'user-1')
        .send({
          name: 'Test',
          description: 'Test',
          steps: [
            {
              id: 'step-1',
              name: 'Step 1',
              description: 'Test',
              order: 1,
              parameters: []
            }
          ]
        });

      await request(app)
        .post(`/api/versions/${versionId}/publish`)
        .set('x-user-id', 'user-1');

      const itpResponse = await request(app)
        .get(`/api/itp/version/${versionId}`)
        .expect(200);

      const itpId = itpResponse.body.id;

      const getResponse = await request(app)
        .get(`/api/itp/${itpId}`)
        .expect(200);

      expect(getResponse.body.id).toBe(itpId);
    });

    it('should return 404 for non-existent ITP', async () => {
      await request(app)
        .get('/api/itp/non-existent')
        .expect(404);
    });
  });

  describe('GET /api/itp/card/:cardId', () => {
    it('should retrieve all ITP plans for a card', async () => {
      const createCardResponse = await request(app)
        .post('/api/process-cards')
        .set('x-user-id', 'user-1')
        .send({
          name: 'Test Card',
          description: 'Test'
        });

      const cardId = createCardResponse.body.card.id;
      const versionId = createCardResponse.body.version.id;

      await request(app)
        .put(`/api/versions/${versionId}`)
        .set('x-user-id', 'user-1')
        .send({
          name: 'Test',
          description: 'Test',
          steps: [
            {
              id: 'step-1',
              name: 'Step 1',
              description: 'Test',
              order: 1,
              parameters: []
            }
          ]
        });

      await request(app)
        .post(`/api/versions/${versionId}/publish`)
        .set('x-user-id', 'user-1');

      const response = await request(app)
        .get(`/api/itp/card/${cardId}`)
        .expect(200);

      expect(Array.isArray(response.body)).toBe(true);
      expect(response.body.length).toBeGreaterThan(0);
      expect(response.body[0].cardId).toBe(cardId);
    });

    it('should return empty array for card with no ITP plans', async () => {
      const response = await request(app)
        .get('/api/itp/card/non-existent')
        .expect(200);

      expect(Array.isArray(response.body)).toBe(true);
      expect(response.body).toHaveLength(0);
    });
  });

  describe('PUT /api/itp/:itpId/checkpoints/:checkpointId', () => {
    it('should update checkpoint status', async () => {
      const createCardResponse = await request(app)
        .post('/api/process-cards')
        .set('x-user-id', 'user-1')
        .send({
          name: 'Test Card',
          description: 'Test'
        });

      const versionId = createCardResponse.body.version.id;

      await request(app)
        .put(`/api/versions/${versionId}`)
        .set('x-user-id', 'user-1')
        .send({
          name: 'Test',
          description: 'Test',
          steps: [
            {
              id: 'step-1',
              name: 'Step 1',
              description: 'Test',
              order: 1,
              parameters: [
                {
                  id: 'param-1',
                  name: 'Param 1',
                  type: 'string',
                  required: true
                }
              ]
            }
          ]
        });

      await request(app)
        .post(`/api/versions/${versionId}/publish`)
        .set('x-user-id', 'user-1');

      const itpResponse = await request(app)
        .get(`/api/itp/version/${versionId}`)
        .expect(200);

      const itpId = itpResponse.body.id;
      const checkpointId = itpResponse.body.checkpoints[0].id;

      const updateResponse = await request(app)
        .put(`/api/itp/${itpId}/checkpoints/${checkpointId}`)
        .set('x-user-id', 'inspector-1')
        .send({
          status: 'PASSED',
          notes: 'Inspection completed successfully',
          inspectedBy: 'inspector-1',
          reason: 'Quality check passed'
        })
        .expect(200);

      expect(updateResponse.body.checkpoints[0].status).toBe('PASSED');
      expect(updateResponse.body.checkpoints[0].notes).toBe('Inspection completed successfully');
      expect(updateResponse.body.checkpoints[0].inspectedBy).toBe('inspector-1');
      expect(updateResponse.body.checkpoints[0].inspectedAt).toBeDefined();
      expect(updateResponse.body.lastModifiedBy).toBe('inspector-1');
    });

    it('should set document regeneration flag', async () => {
      const createCardResponse = await request(app)
        .post('/api/process-cards')
        .set('x-user-id', 'user-1')
        .send({
          name: 'Test Card',
          description: 'Test'
        });

      const versionId = createCardResponse.body.version.id;

      await request(app)
        .put(`/api/versions/${versionId}`)
        .set('x-user-id', 'user-1')
        .send({
          name: 'Test',
          description: 'Test',
          steps: [
            {
              id: 'step-1',
              name: 'Step 1',
              description: 'Test',
              order: 1,
              parameters: [
                {
                  id: 'param-1',
                  name: 'Param 1',
                  type: 'string',
                  required: true
                }
              ]
            }
          ]
        });

      await request(app)
        .post(`/api/versions/${versionId}/publish`)
        .set('x-user-id', 'user-1');

      const itpResponse = await request(app)
        .get(`/api/itp/version/${versionId}`)
        .expect(200);

      const itpId = itpResponse.body.id;
      const checkpointId = itpResponse.body.checkpoints[0].id;

      const updateResponse = await request(app)
        .put(`/api/itp/${itpId}/checkpoints/${checkpointId}`)
        .set('x-user-id', 'user-1')
        .send({
          status: 'PASSED'
        })
        .expect(200);

      expect(updateResponse.body.checkpoints[0].documentRegenerationNeeded).toBe(true);
      expect(updateResponse.body.documentRegenerationRequired).toBe(true);
    });

    it('should return 400 if user ID is missing', async () => {
      await request(app)
        .put('/api/itp/itp-1/checkpoints/checkpoint-1')
        .send({
          status: 'PASSED'
        })
        .expect(400);
    });

    it('should return 400 for invalid status', async () => {
      await request(app)
        .put('/api/itp/itp-1/checkpoints/checkpoint-1')
        .set('x-user-id', 'user-1')
        .send({
          status: 'INVALID_STATUS'
        })
        .expect(400);
    });
  });

  describe('PUT /api/itp/:itpId/checkpoints', () => {
    it('should update multiple checkpoints', async () => {
      const createCardResponse = await request(app)
        .post('/api/process-cards')
        .set('x-user-id', 'user-1')
        .send({
          name: 'Test Card',
          description: 'Test'
        });

      const versionId = createCardResponse.body.version.id;

      await request(app)
        .put(`/api/versions/${versionId}`)
        .set('x-user-id', 'user-1')
        .send({
          name: 'Test',
          description: 'Test',
          steps: [
            {
              id: 'step-1',
              name: 'Step 1',
              description: 'Test',
              order: 1,
              parameters: []
            },
            {
              id: 'step-2',
              name: 'Step 2',
              description: 'Test',
              order: 2,
              parameters: []
            }
          ]
        });

      await request(app)
        .post(`/api/versions/${versionId}/publish`)
        .set('x-user-id', 'user-1');

      const itpResponse = await request(app)
        .get(`/api/itp/version/${versionId}`)
        .expect(200);

      const itpId = itpResponse.body.id;
      const checkpoint1Id = itpResponse.body.checkpoints[0].id;
      const checkpoint2Id = itpResponse.body.checkpoints[1].id;

      const updateResponse = await request(app)
        .put(`/api/itp/${itpId}/checkpoints`)
        .set('x-user-id', 'inspector-1')
        .send({
          checkpoints: [
            {
              checkpointId: checkpoint1Id,
              status: 'PASSED',
              notes: 'Step 1 completed'
            },
            {
              checkpointId: checkpoint2Id,
              status: 'FAILED',
              notes: 'Step 2 needs rework'
            }
          ],
          reason: 'Batch inspection'
        })
        .expect(200);

      expect(updateResponse.body.checkpoints[0].status).toBe('PASSED');
      expect(updateResponse.body.checkpoints[0].notes).toBe('Step 1 completed');
      expect(updateResponse.body.checkpoints[1].status).toBe('FAILED');
      expect(updateResponse.body.checkpoints[1].notes).toBe('Step 2 needs rework');
    });
  });

  describe('DELETE /api/itp/:itpId/checkpoints/:checkpointId/document-flag', () => {
    it('should clear document regeneration flag', async () => {
      const createCardResponse = await request(app)
        .post('/api/process-cards')
        .set('x-user-id', 'user-1')
        .send({
          name: 'Test Card',
          description: 'Test'
        });

      const versionId = createCardResponse.body.version.id;

      await request(app)
        .put(`/api/versions/${versionId}`)
        .set('x-user-id', 'user-1')
        .send({
          name: 'Test',
          description: 'Test',
          steps: [
            {
              id: 'step-1',
              name: 'Step 1',
              description: 'Test',
              order: 1,
              parameters: [
                {
                  id: 'param-1',
                  name: 'Param 1',
                  type: 'string',
                  required: true
                }
              ]
            }
          ]
        });

      await request(app)
        .post(`/api/versions/${versionId}/publish`)
        .set('x-user-id', 'user-1');

      const itpResponse = await request(app)
        .get(`/api/itp/version/${versionId}`)
        .expect(200);

      const itpId = itpResponse.body.id;
      const checkpointId = itpResponse.body.checkpoints[0].id;

      await request(app)
        .put(`/api/itp/${itpId}/checkpoints/${checkpointId}`)
        .set('x-user-id', 'user-1')
        .send({
          status: 'PASSED'
        })
        .expect(200);

      const clearResponse = await request(app)
        .delete(`/api/itp/${itpId}/checkpoints/${checkpointId}/document-flag`)
        .set('x-user-id', 'user-1')
        .expect(200);

      expect(clearResponse.body.checkpoints[0].documentRegenerationNeeded).toBe(false);
      expect(clearResponse.body.documentRegenerationRequired).toBe(false);
    });
  });

  describe('GET /api/itp/:itpId/history', () => {
    it('should retrieve ITP audit history', async () => {
      const createCardResponse = await request(app)
        .post('/api/process-cards')
        .set('x-user-id', 'user-1')
        .send({
          name: 'Test Card',
          description: 'Test'
        });

      const versionId = createCardResponse.body.version.id;

      await request(app)
        .put(`/api/versions/${versionId}`)
        .set('x-user-id', 'user-1')
        .send({
          name: 'Test',
          description: 'Test',
          steps: [
            {
              id: 'step-1',
              name: 'Step 1',
              description: 'Test',
              order: 1,
              parameters: []
            }
          ]
        });

      await request(app)
        .post(`/api/versions/${versionId}/publish`)
        .set('x-user-id', 'user-1');

      const itpResponse = await request(app)
        .get(`/api/itp/version/${versionId}`)
        .expect(200);

      const itpId = itpResponse.body.id;
      const checkpointId = itpResponse.body.checkpoints[0].id;

      await request(app)
        .put(`/api/itp/${itpId}/checkpoints/${checkpointId}`)
        .set('x-user-id', 'inspector-1')
        .send({
          status: 'PASSED',
          reason: 'Quality check'
        })
        .expect(200);

      const historyResponse = await request(app)
        .get(`/api/itp/${itpId}/history`)
        .expect(200);

      expect(Array.isArray(historyResponse.body)).toBe(true);
      expect(historyResponse.body.length).toBeGreaterThanOrEqual(2);
      expect(historyResponse.body[0].action).toBe('CHECKPOINT_UPDATED');
      expect(historyResponse.body[0].performedBy).toBe('inspector-1');
      expect(historyResponse.body[0].reason).toBe('Quality check');
    });
  });
});
