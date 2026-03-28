import { api } from './api';
import type { Transaction, TransactionPage, SpendingSummary } from '../types';

export const transactionService = {
  list: (params: { category?: string; startDate?: string; endDate?: string; page?: number; pageSize?: number } = {}) => {
    const query = new URLSearchParams();
    if (params.category) query.set('category', params.category);
    if (params.startDate) query.set('startDate', params.startDate);
    if (params.endDate) query.set('endDate', params.endDate);
    if (params.page !== undefined) query.set('page', String(params.page));
    if (params.pageSize) query.set('pageSize', String(params.pageSize));
    return api.get<TransactionPage>(`/transactions?${query}`);
  },

  create: (data: {
    amount: number;
    category: string;
    description?: string;
    merchant?: string;
    type: string;
    tags?: Record<string, string>;
  }) => api.post<Transaction>('/transactions', data),

  update: (id: string, data: Partial<Transaction>) =>
    api.patch<Transaction>(`/transactions/${id}`, data),

  delete: (id: string) => api.delete(`/transactions/${id}`),

  summary: (startDate: string, endDate: string) =>
    api.get<SpendingSummary>(`/transactions/summary?startDate=${startDate}&endDate=${endDate}`),
};
