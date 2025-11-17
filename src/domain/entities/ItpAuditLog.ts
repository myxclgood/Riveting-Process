export interface ItpAuditLog {
  id: string;
  itpPlanId: string;
  action: string;
  checkpointId?: string;
  oldValue?: any;
  newValue?: any;
  performedBy: string;
  timestamp: Date;
  reason?: string;
}
