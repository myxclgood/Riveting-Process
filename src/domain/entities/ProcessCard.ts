export interface ProcessCard {
  id: string;
  name: string;
  description: string;
  currentVersionId?: string;
  latestPublishedVersionId?: string;
  createdAt: Date;
  updatedAt: Date;
  createdBy: string;
}
