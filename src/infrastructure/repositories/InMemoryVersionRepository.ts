import { ProcessCardVersion } from '../../domain/entities/ProcessCardVersion';
import { VersionState } from '../../domain/entities/VersionState';
import { IVersionRepository } from './IVersionRepository';

export class InMemoryVersionRepository implements IVersionRepository {
  private versions: Map<string, ProcessCardVersion> = new Map();

  async create(version: ProcessCardVersion): Promise<ProcessCardVersion> {
    this.versions.set(version.id, JSON.parse(JSON.stringify(version)));
    return JSON.parse(JSON.stringify(version));
  }

  async findById(id: string): Promise<ProcessCardVersion | null> {
    const version = this.versions.get(id);
    return version ? JSON.parse(JSON.stringify(version)) : null;
  }

  async findByCardId(cardId: string): Promise<ProcessCardVersion[]> {
    return Array.from(this.versions.values())
      .filter(v => v.cardId === cardId)
      .map(v => JSON.parse(JSON.stringify(v)))
      .sort((a, b) => b.versionNumber - a.versionNumber);
  }

  async findByCardIdAndState(cardId: string, state: VersionState): Promise<ProcessCardVersion[]> {
    return Array.from(this.versions.values())
      .filter(v => v.cardId === cardId && v.state === state)
      .map(v => JSON.parse(JSON.stringify(v)))
      .sort((a, b) => b.versionNumber - a.versionNumber);
  }

  async update(version: ProcessCardVersion): Promise<ProcessCardVersion> {
    if (!this.versions.has(version.id)) {
      throw new Error(`Version with id ${version.id} not found`);
    }
    this.versions.set(version.id, JSON.parse(JSON.stringify(version)));
    return JSON.parse(JSON.stringify(version));
  }

  async getLatestVersionNumber(cardId: string): Promise<number> {
    const versions = await this.findByCardId(cardId);
    return versions.length > 0 ? Math.max(...versions.map(v => v.versionNumber)) : 0;
  }

  async findByCardIdAndVersionNumber(cardId: string, versionNumber: number): Promise<ProcessCardVersion | null> {
    const version = Array.from(this.versions.values())
      .find(v => v.cardId === cardId && v.versionNumber === versionNumber);
    return version ? JSON.parse(JSON.stringify(version)) : null;
  }

  clear(): void {
    this.versions.clear();
  }
}
