import { ItpPlan } from '../../domain/entities/ItpPlan';
import { IItpPlanRepository } from './IItpPlanRepository';

export class InMemoryItpPlanRepository implements IItpPlanRepository {
  private plans: Map<string, ItpPlan> = new Map();

  async create(plan: ItpPlan): Promise<ItpPlan> {
    this.plans.set(plan.id, { ...plan });
    return { ...plan };
  }

  async findById(id: string): Promise<ItpPlan | null> {
    const plan = this.plans.get(id);
    return plan ? { ...plan } : null;
  }

  async findByCardId(cardId: string): Promise<ItpPlan[]> {
    return Array.from(this.plans.values())
      .filter(plan => plan.cardId === cardId)
      .map(plan => ({ ...plan }))
      .sort((a, b) => b.versionNumber - a.versionNumber);
  }

  async findByVersionId(versionId: string): Promise<ItpPlan | null> {
    const plan = Array.from(this.plans.values()).find(p => p.versionId === versionId);
    return plan ? { ...plan } : null;
  }

  async update(plan: ItpPlan): Promise<ItpPlan> {
    this.plans.set(plan.id, { ...plan });
    return { ...plan };
  }

  async delete(id: string): Promise<void> {
    this.plans.delete(id);
  }

  clear(): void {
    this.plans.clear();
  }
}
