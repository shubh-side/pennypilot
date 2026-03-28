import { api } from './api';
import type { Budget } from '../types';

export const budgetService = {
  list: (period?: string) => {
    const query = period ? `?period=${period}` : '';
    return api.get<Budget[]>(`/budgets${query}`);
  },

  create: (data: { category: string; limitAmount: number; period?: string; alertThresholdPercent?: number }) =>
    api.post<Budget>('/budgets', data),

  update: (id: string, data: { limitAmount?: number; alertThresholdPercent?: number }) =>
    api.patch<Budget>(`/budgets/${id}`, data),

  delete: (id: string) => api.delete(`/budgets/${id}`),
};
