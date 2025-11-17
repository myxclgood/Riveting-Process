import { Request, Response } from 'express';
import { VersionService } from '../../domain/services/VersionService';
import { DiffService } from '../../domain/services/DiffService';

export class VersionController {
  constructor(
    private versionService: VersionService,
    private diffService: DiffService
  ) {}

  createVersion = async (req: Request, res: Response): Promise<void> => {
    try {
      const { cardId } = req.params;
      const userId = req.headers['x-user-id'] as string || 'system';

      const version = await this.versionService.createNewVersion(cardId, userId);
      res.status(201).json(version);
    } catch (error) {
      res.status(400).json({ error: (error as Error).message });
    }
  };

  getVersionHistory = async (req: Request, res: Response): Promise<void> => {
    try {
      const { cardId } = req.params;
      const versions = await this.versionService.getVersionHistory(cardId);
      res.json(versions);
    } catch (error) {
      res.status(500).json({ error: (error as Error).message });
    }
  };

  getVersion = async (req: Request, res: Response): Promise<void> => {
    try {
      const { versionId } = req.params;
      const version = await this.versionService.getVersion(versionId);

      if (!version) {
        res.status(404).json({ error: 'Version not found' });
        return;
      }

      res.json(version);
    } catch (error) {
      res.status(500).json({ error: (error as Error).message });
    }
  };

  updateVersion = async (req: Request, res: Response): Promise<void> => {
    try {
      const { versionId } = req.params;
      const userId = req.headers['x-user-id'] as string || 'system';
      const updates = req.body;

      const version = await this.versionService.updateVersion(versionId, updates, userId);
      res.json(version);
    } catch (error) {
      res.status(400).json({ error: (error as Error).message });
    }
  };

  publishVersion = async (req: Request, res: Response): Promise<void> => {
    try {
      const { versionId } = req.params;
      const userId = req.headers['x-user-id'] as string || 'system';

      const version = await this.versionService.publishVersion(versionId, userId);
      res.json(version);
    } catch (error) {
      res.status(400).json({ error: (error as Error).message });
    }
  };

  rollbackVersion = async (req: Request, res: Response): Promise<void> => {
    try {
      const { versionId } = req.params;
      const userId = req.headers['x-user-id'] as string || 'system';

      const version = await this.versionService.rollbackVersion(versionId, userId);
      res.json(version);
    } catch (error) {
      res.status(400).json({ error: (error as Error).message });
    }
  };

  getDiff = async (req: Request, res: Response): Promise<void> => {
    try {
      const { fromVersionId, toVersionId } = req.params;
      const diff = await this.diffService.generateDiff(fromVersionId, toVersionId);
      res.json(diff);
    } catch (error) {
      res.status(400).json({ error: (error as Error).message });
    }
  };
}
