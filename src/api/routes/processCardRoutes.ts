import { Router } from 'express';
import { ProcessCardController } from '../controllers/ProcessCardController';

export function createProcessCardRoutes(controller: ProcessCardController): Router {
  const router = Router();

  router.post('/', controller.createCard);
  router.get('/', controller.getAllCards);
  router.get('/:id', controller.getCard);
  router.put('/:id', controller.updateCard);
  router.delete('/:id', controller.deleteCard);

  return router;
}
