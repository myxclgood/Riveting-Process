import { ItpCheckpointStatus } from './ItpCheckpointStatus';

export interface ItpStepCheckpoint {
  id: string;
  stepId: string;
  stepName: string;
  stepOrder: number;
  status: ItpCheckpointStatus;
  notes?: string;
  inspectedBy?: string;
  inspectedAt?: Date;
  requiresDocument: boolean;
  documentRegenerationNeeded: boolean;
}
