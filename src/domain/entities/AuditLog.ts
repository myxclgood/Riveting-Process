export interface AuditLog {
  id: string;
  cardId: string;
  versionId: string;
  action: string;
  fromState?: string;
  toState?: string;
  performedBy: string;
  timestamp: Date;
  metadata?: Record<string, any>;
}
