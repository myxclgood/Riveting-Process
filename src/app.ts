import express, { Express } from 'express';
import { InMemoryProcessCardRepository } from './infrastructure/repositories/InMemoryProcessCardRepository';
import { InMemoryVersionRepository } from './infrastructure/repositories/InMemoryVersionRepository';
import { InMemoryAuditLogRepository } from './infrastructure/repositories/InMemoryAuditLogRepository';
import { ProcessCardService } from './domain/services/ProcessCardService';
import { VersionService } from './domain/services/VersionService';
import { DiffService } from './domain/services/DiffService';
import { ProcessCardController } from './api/controllers/ProcessCardController';
import { VersionController } from './api/controllers/VersionController';
import { createProcessCardRoutes } from './api/routes/processCardRoutes';
import { createVersionRoutes } from './api/routes/versionRoutes';

export function createApp(): Express {
  const app = express();
  app.use(express.json());

  const cardRepository = new InMemoryProcessCardRepository();
  const versionRepository = new InMemoryVersionRepository();
  const auditLogRepository = new InMemoryAuditLogRepository();

  const cardService = new ProcessCardService(cardRepository);
  const versionService = new VersionService(versionRepository, cardRepository, auditLogRepository);
  const diffService = new DiffService(versionRepository);

  const cardController = new ProcessCardController(cardService, versionService);
  const versionController = new VersionController(versionService, diffService);

  app.use('/api/process-cards', createProcessCardRoutes(cardController));
  app.use('/api', createVersionRoutes(versionController));

  app.get('/health', (req, res) => {
    res.json({ status: 'ok' });
  });

  return app;
}
