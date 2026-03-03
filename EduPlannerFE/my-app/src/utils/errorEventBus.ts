type ErrorListener = (message: string) => void;

const listeners: Set<ErrorListener> = new Set();

export const errorEventBus = {
  subscribe(listener: ErrorListener): () => void {
    listeners.add(listener);
    return () => {
      listeners.delete(listener);
    };
  },

  emit(message: string): void {
    listeners.forEach((listener) => listener(message));
  },
};
