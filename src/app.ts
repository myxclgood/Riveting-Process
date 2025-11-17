import express, { Express } from 'express';
import { InMemoryProcessCardRepository } from './infrastructure/repositories/InMemoryProcessCardRepository';
import { InMemoryVersionRepository } from './infrastructure/repositories/InMemoryVersionRepository';
import { InMemoryAuditLogRepository } from './infrastructure/repositories/InMemoryAuditLogRepository';
import { InMemoryItpPlanRepository } from './infrastructure/repositories/InMemoryItpPlanRepository';
import { InMemoryItpAuditLogRepository } from './infrastructure/repositories/InMemoryItpAuditLogRepository';
import { ProcessCardService } from './domain/services/ProcessCardService';
import { VersionService } from './domain/services/VersionService';
import { DiffService } from './domain/services/DiffService';
import { ItpService } from './domain/services/ItpService';
import { ProcessCardController } from './api/controllers/ProcessCardController';
import { VersionController } from './api/controllers/VersionController';
import { ItpController } from './api/controllers/ItpController';
import { createProcessCardRoutes } from './api/routes/processCardRoutes';
import { createVersionRoutes } from './api/routes/versionRoutes';
import { createItpRoutes } from './api/routes/itpRoutes';

export function createApp(): Express {
  const app = express();
  app.use(express.json());

  const cardRepository = new InMemoryProcessCardRepository();
  const versionRepository = new InMemoryVersionRepository();
  const auditLogRepository = new InMemoryAuditLogRepository();
  const itpPlanRepository = new InMemoryItpPlanRepository();
  const itpAuditLogRepository = new InMemoryItpAuditLogRepository();

  const cardService = new ProcessCardService(cardRepository);
  const itpService = new ItpService(itpPlanRepository, itpAuditLogRepository);
  const versionService = new VersionService(versionRepository, cardRepository, auditLogRepository, itpService);
  const diffService = new DiffService(versionRepository);

  const cardController = new ProcessCardController(cardService, versionService);
  const versionController = new VersionController(versionService, diffService);
  const itpController = new ItpController(itpService);

  app.use('/api/process-cards', createProcessCardRoutes(cardController));
  app.use('/api', createVersionRoutes(versionController));
  app.use('/api/itp', createItpRoutes(itpController));

  app.get('/health', (req, res) => {
    res.json({ status: 'ok' });
  });

  return app;
}
