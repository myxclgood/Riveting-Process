import { Request, Response } from 'express';
import { ItpService } from '../../domain/services/ItpService';
import { ItpCheckpointStatus } from '../../domain/entities/ItpCheckpointStatus';

export class ItpController {
  constructor(private itpService: ItpService) {}

  async getItpPlan(req: Request, res: Response): Promise<void> {
    try {
      const { itpId } = req.params;
      const itpPlan = await this.itpService.getItpPlan(itpId);

      if (!itpPlan) {
        res.status(404).json({ error: 'ITP plan not found' });
        return;
      }

      res.json(itpPlan);
    } catch (error) {
      res.status(500).json({ error: (error as Error).message });
    }
  }

  async getItpPlansByCardId(req: Request, res: Response): Promise<void> {
    try {
      const { cardId } = req.params;
      const itpPlans = await this.itpService.getItpPlansByCardId(cardId);
      res.json(itpPlans);
    } catch (error) {
      res.status(500).json({ error: (error as Error).message });
    }
  }

  async getItpPlanByVersionId(req: Request, res: Response): Promise<void> {
    try {
      const { versionId } = req.params;
      const itpPlan = await this.itpService.getItpPlanByVersionId(versionId);

      if (!itpPlan) {
        res.status(404).json({ error: 'ITP plan not found for this version' });
        return;
      }

      res.json(itpPlan);
    } catch (error) {
      res.status(500).json({ error: (error as Error).message });
    }
  }

  async updateCheckpoint(req: Request, res: Response): Promise<void> {
    try {
      const { itpId, checkpointId } = req.params;
      const userId = req.headers['x-user-id'] as string;
      const { status, notes, inspectedBy, reason } = req.body;

      if (!userId) {
        res.status(400).json({ error: 'User ID is required (x-user-id header)' });
        return;
      }

      if (status && !Object.values(ItpCheckpointStatus).includes(status)) {
        res.status(400).json({ error: 'Invalid checkpoint status' });
        return;
      }

      const updates: any = {};
      if (status !== undefined) updates.status = status;
      if (notes !== undefined) updates.notes = notes;
      if (inspectedBy !== undefined) updates.inspectedBy = inspectedBy;

      const updatedPlan = await this.itpService.updateCheckpoint(
        itpId,
        checkpointId,
        updates,
        userId,
        reason
      );

      res.json(updatedPlan);
    } catch (error) {
      res.status(400).json({ error: (error as Error).message });
    }
  }

  async updateMultipleCheckpoints(req: Request, res: Response): Promise<void> {
    try {
      const { itpId } = req.params;
      const userId = req.headers['x-user-id'] as string;
      const { checkpoints, reason } = req.body;

      if (!userId) {
        res.status(400).json({ error: 'User ID is required (x-user-id header)' });
        return;
      }

      if (!Array.isArray(checkpoints) || checkpoints.length === 0) {
        res.status(400).json({ error: 'checkpoints array is required' });
        return;
      }

      for (const checkpoint of checkpoints) {
        if (checkpoint.status && !Object.values(ItpCheckpointStatus).includes(checkpoint.status)) {
          res.status(400).json({ error: `Invalid checkpoint status: ${checkpoint.status}` });
          return;
        }
      }

      const updatedPlan = await this.itpService.updateMultipleCheckpoints(
        itpId,
        checkpoints,
        userId,
        reason
      );

      res.json(updatedPlan);
    } catch (error) {
      res.status(400).json({ error: (error as Error).message });
    }
  }

  async clearDocumentRegenerationFlag(req: Request, res: Response): Promise<void> {
    try {
      const { itpId, checkpointId } = req.params;
      const userId = req.headers['x-user-id'] as string;

      if (!userId) {
        res.status(400).json({ error: 'User ID is required (x-user-id header)' });
        return;
      }

      const updatedPlan = await this.itpService.clearDocumentRegenerationFlag(
        itpId,
        checkpointId,
        userId
      );

      res.json(updatedPlan);
    } catch (error) {
      res.status(400).json({ error: (error as Error).message });
    }
  }

  async getItpHistory(req: Request, res: Response): Promise<void> {
    try {
      const { itpId } = req.params;
      const history = await this.itpService.getItpHistory(itpId);
      res.json(history);
    } catch (error) {
      res.status(500).json({ error: (error as Error).message });
    }
  }
}
