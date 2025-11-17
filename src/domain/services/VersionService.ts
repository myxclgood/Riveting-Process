import { v4 as uuidv4 } from 'uuid';
import { ProcessCardVersion } from '../entities/ProcessCardVersion';
import { ProcessCard } from '../entities/ProcessCard';
import { VersionState } from '../entities/VersionState';
import { IVersionRepository } from '../../infrastructure/repositories/IVersionRepository';
import { IProcessCardRepository } from '../../infrastructure/repositories/IProcessCardRepository';
import { IAuditLogRepository } from '../../infrastructure/repositories/IAuditLogRepository';
import { AuditLog } from '../entities/AuditLog';
import { ItpService } from './ItpService';

export class VersionService {
  constructor(
    private versionRepository: IVersionRepository,
    private cardRepository: IProcessCardRepository,
    private auditLogRepository: IAuditLogRepository,
    private itpService?: ItpService
  ) {}

  async createInitialVersion(card: ProcessCard, userId: string): Promise<ProcessCardVersion> {
    const version: ProcessCardVersion = {
      id: uuidv4(),
      cardId: card.id,
      versionNumber: 1,
      state: VersionState.DRAFT,
      name: card.name,
      description: card.description,
      steps: [],
      createdAt: new Date(),
      updatedAt: new Date(),
      createdBy: userId
    };

    const createdVersion = await this.versionRepository.create(version);
    await this.emitAuditEvent(card.id, version.id, 'VERSION_CREATED', undefined, VersionState.DRAFT, userId);
    
    card.currentVersionId = createdVersion.id;
    await this.cardRepository.update(card);

    return createdVersion;
  }

  async createNewVersion(cardId: string, userId: string): Promise<ProcessCardVersion> {
    const card = await this.cardRepository.findById(cardId);
    if (!card) {
      throw new Error(`Card with id ${cardId} not found`);
    }

    const existingDrafts = await this.versionRepository.findByCardIdAndState(cardId, VersionState.DRAFT);
    if (existingDrafts.length > 0) {
      throw new Error('Cannot create new version: a draft version already exists');
    }

    const latestVersionNumber = await this.versionRepository.getLatestVersionNumber(cardId);
    let baseVersion: ProcessCardVersion | null = null;
    
    if (card.latestPublishedVersionId) {
      baseVersion = await this.versionRepository.findById(card.latestPublishedVersionId);
    } else if (card.currentVersionId) {
      baseVersion = await this.versionRepository.findById(card.currentVersionId);
    }

    const newVersion: ProcessCardVersion = {
      id: uuidv4(),
      cardId: cardId,
      versionNumber: latestVersionNumber + 1,
      state: VersionState.DRAFT,
      name: baseVersion?.name || card.name,
      description: baseVersion?.description || card.description,
      steps: baseVersion ? JSON.parse(JSON.stringify(baseVersion.steps)) : [],
      createdAt: new Date(),
      updatedAt: new Date(),
      createdBy: userId
    };

    const createdVersion = await this.versionRepository.create(newVersion);
    await this.emitAuditEvent(cardId, createdVersion.id, 'VERSION_CREATED', undefined, VersionState.DRAFT, userId);

    card.currentVersionId = createdVersion.id;
    card.updatedAt = new Date();
    await this.cardRepository.update(card);

    return createdVersion;
  }

  async updateVersion(versionId: string, updates: Partial<ProcessCardVersion>, userId: string): Promise<ProcessCardVersion> {
    const version = await this.versionRepository.findById(versionId);
    if (!version) {
      throw new Error(`Version with id ${versionId} not found`);
    }

    if (version.state !== VersionState.DRAFT) {
      throw new Error(`Cannot update version: version is ${version.state}, only DRAFT versions can be edited`);
    }

    const updatedVersion: ProcessCardVersion = {
      ...version,
      ...updates,
      id: version.id,
      cardId: version.cardId,
      versionNumber: version.versionNumber,
      state: version.state,
      createdAt: version.createdAt,
      updatedAt: new Date(),
      createdBy: version.createdBy
    };

    const result = await this.versionRepository.update(updatedVersion);
    await this.emitAuditEvent(version.cardId, versionId, 'VERSION_UPDATED', undefined, undefined, userId);

    return result;
  }

  async publishVersion(versionId: string, userId: string): Promise<ProcessCardVersion> {
    const version = await this.versionRepository.findById(versionId);
    if (!version) {
      throw new Error(`Version with id ${versionId} not found`);
    }

    if (version.state !== VersionState.DRAFT) {
      throw new Error(`Cannot publish version: version is ${version.state}, only DRAFT versions can be published`);
    }

    this.validateVersionForPublish(version);

    version.state = VersionState.PUBLISHED;
    version.publishedAt = new Date();
    version.updatedAt = new Date();

    const updatedVersion = await this.versionRepository.update(version);
    await this.emitAuditEvent(version.cardId, versionId, 'VERSION_PUBLISHED', VersionState.DRAFT, VersionState.PUBLISHED, userId);

    const card = await this.cardRepository.findById(version.cardId);
    if (card) {
      card.latestPublishedVersionId = versionId;
      card.updatedAt = new Date();
      await this.cardRepository.update(card);
    }

    if (this.itpService) {
      await this.itpService.generateItpFromVersion(updatedVersion, userId);
    }

    return updatedVersion;
  }

  async rollbackVersion(versionId: string, userId: string): Promise<ProcessCardVersion> {
    const version = await this.versionRepository.findById(versionId);
    if (!version) {
      throw new Error(`Version with id ${versionId} not found`);
    }

    if (version.state === VersionState.ARCHIVED) {
      throw new Error('Version is already archived');
    }

    const oldState = version.state;
    version.state = VersionState.ARCHIVED;
    version.updatedAt = new Date();

    const updatedVersion = await this.versionRepository.update(version);
    await this.emitAuditEvent(version.cardId, versionId, 'VERSION_ROLLED_BACK', oldState, VersionState.ARCHIVED, userId);

    return updatedVersion;
  }

  async getVersionHistory(cardId: string): Promise<ProcessCardVersion[]> {
    return this.versionRepository.findByCardId(cardId);
  }

  async getVersion(versionId: string): Promise<ProcessCardVersion | null> {
    return this.versionRepository.findById(versionId);
  }

  private validateVersionForPublish(version: ProcessCardVersion): void {
    if (!version.name || version.name.trim() === '') {
      throw new Error('Cannot publish version: name is required');
    }

    if (!version.description || version.description.trim() === '') {
      throw new Error('Cannot publish version: description is required');
    }

    if (!version.steps || version.steps.length === 0) {
      throw new Error('Cannot publish version: at least one step is required');
    }

    for (const step of version.steps) {
      if (!step.name || step.name.trim() === '') {
        throw new Error('Cannot publish version: all steps must have a name');
      }
    }
  }

  private async emitAuditEvent(
    cardId: string,
    versionId: string,
    action: string,
    fromState: VersionState | undefined,
    toState: VersionState | undefined,
    userId: string
  ): Promise<void> {
    const auditLog: AuditLog = {
      id: uuidv4(),
      cardId,
      versionId,
      action,
      fromState,
      toState,
      performedBy: userId,
      timestamp: new Date()
    };

    await this.auditLogRepository.create(auditLog);
  }
}
