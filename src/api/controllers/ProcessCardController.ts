import { Request, Response } from 'express';
import { ProcessCardService } from '../../domain/services/ProcessCardService';
import { VersionService } from '../../domain/services/VersionService';

export class ProcessCardController {
  constructor(
    private cardService: ProcessCardService,
    private versionService: VersionService
  ) {}

  createCard = async (req: Request, res: Response): Promise<void> => {
    try {
      const { name, description } = req.body;
      const userId = req.headers['x-user-id'] as string || 'system';

      if (!name || !description) {
        res.status(400).json({ error: 'Name and description are required' });
        return;
      }

      const card = await this.cardService.createCard(name, description, userId);
      const initialVersion = await this.versionService.createInitialVersion(card, userId);

      res.status(201).json({ card, version: initialVersion });
    } catch (error) {
      res.status(500).json({ error: (error as Error).message });
    }
  };

  getCard = async (req: Request, res: Response): Promise<void> => {
    try {
      const { id } = req.params;
      const card = await this.cardService.getCard(id);

      if (!card) {
        res.status(404).json({ error: 'Card not found' });
        return;
      }

      res.json(card);
    } catch (error) {
      res.status(500).json({ error: (error as Error).message });
    }
  };

  getAllCards = async (req: Request, res: Response): Promise<void> => {
    try {
      const cards = await this.cardService.getAllCards();
      res.json(cards);
    } catch (error) {
      res.status(500).json({ error: (error as Error).message });
    }
  };

  updateCard = async (req: Request, res: Response): Promise<void> => {
    try {
      const { id } = req.params;
      const { name, description } = req.body;

      if (!name || !description) {
        res.status(400).json({ error: 'Name and description are required' });
        return;
      }

      const card = await this.cardService.updateCard(id, name, description);
      res.json(card);
    } catch (error) {
      res.status(500).json({ error: (error as Error).message });
    }
  };

  deleteCard = async (req: Request, res: Response): Promise<void> => {
    try {
      const { id } = req.params;
      await this.cardService.deleteCard(id);
      res.status(204).send();
    } catch (error) {
      res.status(500).json({ error: (error as Error).message });
    }
  };
}
