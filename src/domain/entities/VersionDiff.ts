export interface ParameterDiff {
  parameterId: string;
  field: string;
  oldValue: any;
  newValue: any;
}

export interface StepDiff {
  stepId: string;
  changeType: 'added' | 'removed' | 'modified';
  field?: string;
  oldValue?: any;
  newValue?: any;
  parameterDiffs?: ParameterDiff[];
}

export interface VersionDiff {
  fromVersionId: string;
  toVersionId: string;
  fromVersionNumber: number;
  toVersionNumber: number;
  cardDiffs: Array<{
    field: string;
    oldValue: any;
    newValue: any;
  }>;
  stepDiffs: StepDiff[];
  summary: {
    stepsAdded: number;
    stepsRemoved: number;
    stepsModified: number;
    parametersChanged: number;
  };
}
