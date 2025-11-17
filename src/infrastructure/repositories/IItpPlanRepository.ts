import { ItpPlan } from '../../domain/entities/ItpPlan';

export interface IItpPlanRepository {
  create(plan: ItpPlan): Promise<ItpPlan>;
  findById(id: string): Promise<ItpPlan | null>;
  findByCardId(cardId: string): Promise<ItpPlan[]>;
  findByVersionId(versionId: string): Promise<ItpPlan | null>;
  update(plan: ItpPlan): Promise<ItpPlan>;
  delete(id: string): Promise<void>;
}
