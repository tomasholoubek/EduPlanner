type PlanStatusListener = () => void;

const listeners: Set<PlanStatusListener> = new Set();

export const planEventBus = {
  subscribe(listener: PlanStatusListener): () => void {
    listeners.add(listener);
    return () => {
      listeners.delete(listener);
    };
  },

  emit(): void {
    listeners.forEach((listener) => listener());
  },
};
