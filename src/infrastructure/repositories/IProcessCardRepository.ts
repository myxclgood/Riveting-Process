import { ProcessCard } from '../../domain/entities/ProcessCard';

export interface IProcessCardRepository {
  create(card: ProcessCard): Promise<ProcessCard>;
  findById(id: string): Promise<ProcessCard | null>;
  update(card: ProcessCard): Promise<ProcessCard>;
  delete(id: string): Promise<void>;
  findAll(): Promise<ProcessCard[]>;
}
