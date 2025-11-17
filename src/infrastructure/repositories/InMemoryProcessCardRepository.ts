import { ProcessCard } from '../../domain/entities/ProcessCard';
import { IProcessCardRepository } from './IProcessCardRepository';

export class InMemoryProcessCardRepository implements IProcessCardRepository {
  private cards: Map<string, ProcessCard> = new Map();

  async create(card: ProcessCard): Promise<ProcessCard> {
    this.cards.set(card.id, { ...card });
    return { ...card };
  }

  async findById(id: string): Promise<ProcessCard | null> {
    const card = this.cards.get(id);
    return card ? { ...card } : null;
  }

  async update(card: ProcessCard): Promise<ProcessCard> {
    if (!this.cards.has(card.id)) {
      throw new Error(`Card with id ${card.id} not found`);
    }
    this.cards.set(card.id, { ...card });
    return { ...card };
  }

  async delete(id: string): Promise<void> {
    this.cards.delete(id);
  }

  async findAll(): Promise<ProcessCard[]> {
    return Array.from(this.cards.values()).map(card => ({ ...card }));
  }

  clear(): void {
    this.cards.clear();
  }
}
