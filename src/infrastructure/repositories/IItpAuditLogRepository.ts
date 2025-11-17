import { ItpAuditLog } from '../../domain/entities/ItpAuditLog';

export interface IItpAuditLogRepository {
  create(log: ItpAuditLog): Promise<ItpAuditLog>;
  findByItpPlanId(itpPlanId: string): Promise<ItpAuditLog[]>;
}
