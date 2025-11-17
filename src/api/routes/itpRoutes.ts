import { Router } from 'express';
import { ItpController } from '../controllers/ItpController';

export function createItpRoutes(controller: ItpController): Router {
  const router = Router();

  router.get('/card/:cardId', (req, res) => controller.getItpPlansByCardId(req, res));
  router.get('/version/:versionId', (req, res) => controller.getItpPlanByVersionId(req, res));
  router.get('/:itpId/history', (req, res) => controller.getItpHistory(req, res));
  router.put('/:itpId/checkpoints', (req, res) => controller.updateMultipleCheckpoints(req, res));
  router.put('/:itpId/checkpoints/:checkpointId', (req, res) => controller.updateCheckpoint(req, res));
  router.delete('/:itpId/checkpoints/:checkpointId/document-flag', (req, res) => 
    controller.clearDocumentRegenerationFlag(req, res)
  );
  router.get('/:itpId', (req, res) => controller.getItpPlan(req, res));

  return router;
}
