import { VersionState } from './VersionState';
import { ProcessStep } from './ProcessStep';

export interface ProcessCardVersion {
  id: string;
  cardId: string;
  versionNumber: number;
  state: VersionState;
  name: string;
  description: string;
  steps: ProcessStep[];
  createdAt: Date;
  updatedAt: Date;
  publishedAt?: Date;
  createdBy: string;
}
