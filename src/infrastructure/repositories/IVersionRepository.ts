import { ProcessCardVersion } from '../../domain/entities/ProcessCardVersion';
import { VersionState } from '../../domain/entities/VersionState';

export interface IVersionRepository {
  create(version: ProcessCardVersion): Promise<ProcessCardVersion>;
  findById(id: string): Promise<ProcessCardVersion | null>;
  findByCardId(cardId: string): Promise<ProcessCardVersion[]>;
  findByCardIdAndState(cardId: string, state: VersionState): Promise<ProcessCardVersion[]>;
  update(version: ProcessCardVersion): Promise<ProcessCardVersion>;
  getLatestVersionNumber(cardId: string): Promise<number>;
  findByCardIdAndVersionNumber(cardId: string, versionNumber: number): Promise<ProcessCardVersion | null>;
}
