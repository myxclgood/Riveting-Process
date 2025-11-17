import { v4 as uuidv4 } from 'uuid';
import { ProcessCard } from '../entities/ProcessCard';
import { IProcessCardRepository } from '../../infrastructure/repositories/IProcessCardRepository';

export class ProcessCardService {
  constructor(private cardRepository: IProcessCardRepository) {}

  async createCard(name: string, description: string, userId: string): Promise<ProcessCard> {
    const card: ProcessCard = {
      id: uuidv4(),
      name,
      description,
      createdAt: new Date(),
      updatedAt: new Date(),
      createdBy: userId
    };

    return this.cardRepository.create(card);
  }

  async getCard(id: string): Promise<ProcessCard | null> {
    return this.cardRepository.findById(id);
  }

  async getAllCards(): Promise<ProcessCard[]> {
    return this.cardRepository.findAll();
  }

  async updateCard(id: string, name: string, description: string): Promise<ProcessCard> {
    const card = await this.cardRepository.findById(id);
    if (!card) {
      throw new Error(`Card with id ${id} not found`);
    }

    card.name = name;
    card.description = description;
    card.updatedAt = new Date();

    return this.cardRepository.update(card);
  }

  async deleteCard(id: string): Promise<void> {
    return this.cardRepository.delete(id);
  }
}
