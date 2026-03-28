import { api } from './api';
import type { MonthData, CategorySlice } from '../types';

export const analyticsService = {
  trend: (startDate: string, endDate: string, granularity = 'DAILY') =>
    api.get<{ dataPoints: { date: string; amount: number; label: string }[] }>(
      `/analytics/trend?startDate=${startDate}&endDate=${endDate}&granularity=${granularity}`
    ),

  categories: (startDate: string, endDate: string) =>
    api.get<{ categories: CategorySlice[]; total: number }>(
      `/analytics/categories?startDate=${startDate}&endDate=${endDate}`
    ),

  monthly: (months = 6) =>
    api.get<{ months: MonthData[] }>(`/analytics/monthly?months=${months}`),
};
