import { v4 as uuidv4 } from 'uuid';
import { ItpPlan } from '../entities/ItpPlan';
import { ItpStepCheckpoint } from '../entities/ItpStepCheckpoint';
import { ItpCheckpointStatus } from '../entities/ItpCheckpointStatus';
import { ItpAuditLog } from '../entities/ItpAuditLog';
import { ProcessCardVersion } from '../entities/ProcessCardVersion';
import { IItpPlanRepository } from '../../infrastructure/repositories/IItpPlanRepository';
import { IItpAuditLogRepository } from '../../infrastructure/repositories/IItpAuditLogRepository';

export class ItpService {
  constructor(
    private itpPlanRepository: IItpPlanRepository,
    private itpAuditLogRepository: IItpAuditLogRepository
  ) {}

  async generateItpFromVersion(version: ProcessCardVersion, userId: string): Promise<ItpPlan> {
    const existingItp = await this.itpPlanRepository.findByVersionId(version.id);
    if (existingItp) {
      throw new Error(`ITP plan already exists for version ${version.id}`);
    }

    const checkpoints: ItpStepCheckpoint[] = version.steps.map(step => ({
      id: uuidv4(),
      stepId: step.id,
      stepName: step.name,
      stepOrder: step.order,
      status: ItpCheckpointStatus.PENDING,
      requiresDocument: step.parameters.length > 0,
      documentRegenerationNeeded: false
    }));

    const itpPlan: ItpPlan = {
      id: uuidv4(),
      cardId: version.cardId,
      versionId: version.id,
      versionNumber: version.versionNumber,
      name: `ITP - ${version.name} (v${version.versionNumber})`,
      description: `Inspection and Test Plan for ${version.name}`,
      checkpoints,
      createdAt: new Date(),
      updatedAt: new Date(),
      createdBy: userId,
      documentRegenerationRequired: false
    };

    const created = await this.itpPlanRepository.create(itpPlan);
    await this.emitAuditEvent(created.id, 'ITP_CREATED', undefined, undefined, undefined, userId);

    return created;
  }

  async getItpPlan(itpId: string): Promise<ItpPlan | null> {
    return this.itpPlanRepository.findById(itpId);
  }

  async getItpPlansByCardId(cardId: string): Promise<ItpPlan[]> {
    return this.itpPlanRepository.findByCardId(cardId);
  }

  async getItpPlanByVersionId(versionId: string): Promise<ItpPlan | null> {
    return this.itpPlanRepository.findByVersionId(versionId);
  }

  async updateCheckpoint(
    itpId: string,
    checkpointId: string,
    updates: {
      status?: ItpCheckpointStatus;
      notes?: string;
      inspectedBy?: string;
    },
    userId: string,
    reason?: string
  ): Promise<ItpPlan> {
    const itpPlan = await this.itpPlanRepository.findById(itpId);
    if (!itpPlan) {
      throw new Error(`ITP plan with id ${itpId} not found`);
    }

    const checkpoint = itpPlan.checkpoints.find(cp => cp.id === checkpointId);
    if (!checkpoint) {
      throw new Error(`Checkpoint with id ${checkpointId} not found in ITP plan`);
    }

    const oldValue = { ...checkpoint };

    if (updates.status !== undefined) {
      checkpoint.status = updates.status;
    }
    if (updates.notes !== undefined) {
      checkpoint.notes = updates.notes;
    }
    if (updates.inspectedBy !== undefined) {
      checkpoint.inspectedBy = updates.inspectedBy;
    }
    
    if (updates.status && [ItpCheckpointStatus.PASSED, ItpCheckpointStatus.FAILED].includes(updates.status)) {
      checkpoint.inspectedAt = new Date();
    }

    if (checkpoint.requiresDocument && updates.status) {
      checkpoint.documentRegenerationNeeded = true;
      itpPlan.documentRegenerationRequired = true;
    }

    itpPlan.updatedAt = new Date();
    itpPlan.lastModifiedBy = userId;

    const updated = await this.itpPlanRepository.update(itpPlan);
    await this.emitAuditEvent(
      itpId,
      'CHECKPOINT_UPDATED',
      checkpointId,
      oldValue,
      checkpoint,
      userId,
      reason
    );

    return updated;
  }

  async updateMultipleCheckpoints(
    itpId: string,
    checkpointUpdates: Array<{
      checkpointId: string;
      status?: ItpCheckpointStatus;
      notes?: string;
      inspectedBy?: string;
    }>,
    userId: string,
    reason?: string
  ): Promise<ItpPlan> {
    const itpPlan = await this.itpPlanRepository.findById(itpId);
    if (!itpPlan) {
      throw new Error(`ITP plan with id ${itpId} not found`);
    }

    for (const update of checkpointUpdates) {
      const checkpoint = itpPlan.checkpoints.find(cp => cp.id === update.checkpointId);
      if (!checkpoint) {
        throw new Error(`Checkpoint with id ${update.checkpointId} not found in ITP plan`);
      }

      const oldValue = { ...checkpoint };

      if (update.status !== undefined) {
        checkpoint.status = update.status;
      }
      if (update.notes !== undefined) {
        checkpoint.notes = update.notes;
      }
      if (update.inspectedBy !== undefined) {
        checkpoint.inspectedBy = update.inspectedBy;
      }

      if (update.status && [ItpCheckpointStatus.PASSED, ItpCheckpointStatus.FAILED].includes(update.status)) {
        checkpoint.inspectedAt = new Date();
      }

      if (checkpoint.requiresDocument && update.status) {
        checkpoint.documentRegenerationNeeded = true;
        itpPlan.documentRegenerationRequired = true;
      }

      await this.emitAuditEvent(
        itpId,
        'CHECKPOINT_UPDATED',
        update.checkpointId,
        oldValue,
        checkpoint,
        userId,
        reason
      );
    }

    itpPlan.updatedAt = new Date();
    itpPlan.lastModifiedBy = userId;

    return this.itpPlanRepository.update(itpPlan);
  }

  async clearDocumentRegenerationFlag(itpId: string, checkpointId: string, userId: string): Promise<ItpPlan> {
    const itpPlan = await this.itpPlanRepository.findById(itpId);
    if (!itpPlan) {
      throw new Error(`ITP plan with id ${itpId} not found`);
    }

    const checkpoint = itpPlan.checkpoints.find(cp => cp.id === checkpointId);
    if (!checkpoint) {
      throw new Error(`Checkpoint with id ${checkpointId} not found in ITP plan`);
    }

    checkpoint.documentRegenerationNeeded = false;

    const anyRegenerationNeeded = itpPlan.checkpoints.some(cp => cp.documentRegenerationNeeded);
    itpPlan.documentRegenerationRequired = anyRegenerationNeeded;
    itpPlan.updatedAt = new Date();

    const updated = await this.itpPlanRepository.update(itpPlan);
    await this.emitAuditEvent(
      itpId,
      'DOCUMENT_REGENERATION_FLAG_CLEARED',
      checkpointId,
      undefined,
      undefined,
      userId
    );

    return updated;
  }

  async getItpHistory(itpId: string): Promise<ItpAuditLog[]> {
    return this.itpAuditLogRepository.findByItpPlanId(itpId);
  }

  private async emitAuditEvent(
    itpPlanId: string,
    action: string,
    checkpointId: string | undefined,
    oldValue: any,
    newValue: any,
    userId: string,
    reason?: string
  ): Promise<void> {
    const auditLog: ItpAuditLog = {
      id: uuidv4(),
      itpPlanId,
      action,
      checkpointId,
      oldValue,
      newValue,
      performedBy: userId,
      timestamp: new Date(),
      reason
    };

    await this.itpAuditLogRepository.create(auditLog);
  }
}
