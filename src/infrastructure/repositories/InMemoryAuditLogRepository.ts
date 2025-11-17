import { AuditLog } from '../../domain/entities/AuditLog';
import { IAuditLogRepository } from './IAuditLogRepository';

export class InMemoryAuditLogRepository implements IAuditLogRepository {
  private logs: Map<string, AuditLog> = new Map();

  async create(log: AuditLog): Promise<AuditLog> {
    this.logs.set(log.id, { ...log });
    return { ...log };
  }

  async findByCardId(cardId: string): Promise<AuditLog[]> {
    return Array.from(this.logs.values())
      .filter(log => log.cardId === cardId)
      .sort((a, b) => b.timestamp.getTime() - a.timestamp.getTime());
  }

  async findByVersionId(versionId: string): Promise<AuditLog[]> {
    return Array.from(this.logs.values())
      .filter(log => log.versionId === versionId)
      .sort((a, b) => b.timestamp.getTime() - a.timestamp.getTime());
  }

  clear(): void {
    this.logs.clear();
  }
}
