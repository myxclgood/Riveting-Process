import { ItpAuditLog } from '../../domain/entities/ItpAuditLog';
import { IItpAuditLogRepository } from './IItpAuditLogRepository';

export class InMemoryItpAuditLogRepository implements IItpAuditLogRepository {
  private logs: ItpAuditLog[] = [];

  async create(log: ItpAuditLog): Promise<ItpAuditLog> {
    this.logs.push({ ...log });
    return { ...log };
  }

  async findByItpPlanId(itpPlanId: string): Promise<ItpAuditLog[]> {
    return this.logs
      .filter(log => log.itpPlanId === itpPlanId)
      .map(log => ({ ...log }))
      .sort((a, b) => b.timestamp.getTime() - a.timestamp.getTime());
  }

  clear(): void {
    this.logs = [];
  }
}
