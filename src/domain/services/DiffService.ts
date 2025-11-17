import { ProcessCardVersion } from '../entities/ProcessCardVersion';
import { ProcessStep } from '../entities/ProcessStep';
import { ProcessParameter } from '../entities/ProcessParameter';
import { VersionDiff, StepDiff, ParameterDiff } from '../entities/VersionDiff';
import { IVersionRepository } from '../../infrastructure/repositories/IVersionRepository';

export class DiffService {
  constructor(private versionRepository: IVersionRepository) {}

  async generateDiff(fromVersionId: string, toVersionId: string): Promise<VersionDiff> {
    const fromVersion = await this.versionRepository.findById(fromVersionId);
    const toVersion = await this.versionRepository.findById(toVersionId);

    if (!fromVersion) {
      throw new Error(`Version with id ${fromVersionId} not found`);
    }

    if (!toVersion) {
      throw new Error(`Version with id ${toVersionId} not found`);
    }

    if (fromVersion.cardId !== toVersion.cardId) {
      throw new Error('Cannot compare versions from different cards');
    }

    const cardDiffs = this.compareCardMetadata(fromVersion, toVersion);
    const stepDiffs = this.compareSteps(fromVersion.steps, toVersion.steps);

    const summary = {
      stepsAdded: stepDiffs.filter(d => d.changeType === 'added').length,
      stepsRemoved: stepDiffs.filter(d => d.changeType === 'removed').length,
      stepsModified: stepDiffs.filter(d => d.changeType === 'modified').length,
      parametersChanged: stepDiffs.reduce((sum, d) => sum + (d.parameterDiffs?.length || 0), 0)
    };

    return {
      fromVersionId,
      toVersionId,
      fromVersionNumber: fromVersion.versionNumber,
      toVersionNumber: toVersion.versionNumber,
      cardDiffs,
      stepDiffs,
      summary
    };
  }

  private compareCardMetadata(from: ProcessCardVersion, to: ProcessCardVersion): Array<{ field: string; oldValue: any; newValue: any }> {
    const diffs: Array<{ field: string; oldValue: any; newValue: any }> = [];

    if (from.name !== to.name) {
      diffs.push({ field: 'name', oldValue: from.name, newValue: to.name });
    }

    if (from.description !== to.description) {
      diffs.push({ field: 'description', oldValue: from.description, newValue: to.description });
    }

    return diffs;
  }

  private compareSteps(fromSteps: ProcessStep[], toSteps: ProcessStep[]): StepDiff[] {
    const diffs: StepDiff[] = [];
    const fromStepMap = new Map(fromSteps.map(s => [s.id, s]));
    const toStepMap = new Map(toSteps.map(s => [s.id, s]));

    for (const toStep of toSteps) {
      if (!fromStepMap.has(toStep.id)) {
        diffs.push({
          stepId: toStep.id,
          changeType: 'added',
          newValue: toStep
        });
      } else {
        const fromStep = fromStepMap.get(toStep.id)!;
        const stepDiff = this.compareStep(fromStep, toStep);
        if (stepDiff) {
          diffs.push(stepDiff);
        }
      }
    }

    for (const fromStep of fromSteps) {
      if (!toStepMap.has(fromStep.id)) {
        diffs.push({
          stepId: fromStep.id,
          changeType: 'removed',
          oldValue: fromStep
        });
      }
    }

    return diffs;
  }

  private compareStep(from: ProcessStep, to: ProcessStep): StepDiff | null {
    const changes: StepDiff = {
      stepId: from.id,
      changeType: 'modified',
      parameterDiffs: []
    };

    let hasChanges = false;

    if (from.name !== to.name) {
      changes.field = 'name';
      changes.oldValue = from.name;
      changes.newValue = to.name;
      hasChanges = true;
    }

    if (from.description !== to.description) {
      if (!changes.field) {
        changes.field = 'description';
        changes.oldValue = from.description;
        changes.newValue = to.description;
      }
      hasChanges = true;
    }

    if (from.order !== to.order) {
      if (!changes.field) {
        changes.field = 'order';
        changes.oldValue = from.order;
        changes.newValue = to.order;
      }
      hasChanges = true;
    }

    const parameterDiffs = this.compareParameters(from.parameters, to.parameters);
    if (parameterDiffs.length > 0) {
      changes.parameterDiffs = parameterDiffs;
      hasChanges = true;
    }

    return hasChanges ? changes : null;
  }

  private compareParameters(fromParams: ProcessParameter[], toParams: ProcessParameter[]): ParameterDiff[] {
    const diffs: ParameterDiff[] = [];
    const fromParamMap = new Map(fromParams.map(p => [p.id, p]));
    const toParamMap = new Map(toParams.map(p => [p.id, p]));

    for (const toParam of toParams) {
      if (!fromParamMap.has(toParam.id)) {
        diffs.push({
          parameterId: toParam.id,
          field: 'added',
          oldValue: null,
          newValue: toParam
        });
      } else {
        const fromParam = fromParamMap.get(toParam.id)!;
        const paramDiffs = this.compareParameter(fromParam, toParam);
        diffs.push(...paramDiffs);
      }
    }

    for (const fromParam of fromParams) {
      if (!toParamMap.has(fromParam.id)) {
        diffs.push({
          parameterId: fromParam.id,
          field: 'removed',
          oldValue: fromParam,
          newValue: null
        });
      }
    }

    return diffs;
  }

  private compareParameter(from: ProcessParameter, to: ProcessParameter): ParameterDiff[] {
    const diffs: ParameterDiff[] = [];

    if (from.name !== to.name) {
      diffs.push({ parameterId: from.id, field: 'name', oldValue: from.name, newValue: to.name });
    }

    if (from.type !== to.type) {
      diffs.push({ parameterId: from.id, field: 'type', oldValue: from.type, newValue: to.type });
    }

    if (from.required !== to.required) {
      diffs.push({ parameterId: from.id, field: 'required', oldValue: from.required, newValue: to.required });
    }

    if (from.defaultValue !== to.defaultValue) {
      diffs.push({ parameterId: from.id, field: 'defaultValue', oldValue: from.defaultValue, newValue: to.defaultValue });
    }

    if (from.description !== to.description) {
      diffs.push({ parameterId: from.id, field: 'description', oldValue: from.description, newValue: to.description });
    }

    return diffs;
  }
}
