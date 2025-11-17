import { AuditLog } from '../../domain/entities/AuditLog';

export interface IAuditLogRepository {
  create(log: AuditLog): Promise<AuditLog>;
  findByCardId(cardId: string): Promise<AuditLog[]>;
  findByVersionId(versionId: string): Promise<AuditLog[]>;
}
