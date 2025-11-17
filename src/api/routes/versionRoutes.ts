import { Router } from 'express';
import { VersionController } from '../controllers/VersionController';

export function createVersionRoutes(controller: VersionController): Router {
  const router = Router();

  router.post('/cards/:cardId/versions', controller.createVersion);
  router.get('/cards/:cardId/versions', controller.getVersionHistory);
  router.get('/versions/:versionId', controller.getVersion);
  router.put('/versions/:versionId', controller.updateVersion);
  router.post('/versions/:versionId/publish', controller.publishVersion);
  router.post('/versions/:versionId/rollback', controller.rollbackVersion);
  router.get('/versions/:fromVersionId/diff/:toVersionId', controller.getDiff);

  return router;
}
