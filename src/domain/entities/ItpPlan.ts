import { ItpStepCheckpoint } from './ItpStepCheckpoint';

export interface ItpPlan {
  id: string;
  cardId: string;
  versionId: string;
  versionNumber: number;
  name: string;
  description: string;
  checkpoints: ItpStepCheckpoint[];
  createdAt: Date;
  updatedAt: Date;
  createdBy: string;
  lastModifiedBy?: string;
  documentRegenerationRequired: boolean;
}
