import { ProcessParameter } from './ProcessParameter';

export interface ProcessStep {
  id: string;
  name: string;
  description: string;
  order: number;
  parameters: ProcessParameter[];
}
