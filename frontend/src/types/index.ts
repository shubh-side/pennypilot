export interface User {
  id: string;
  email: string;
  displayName: string;
  currency: string;
  timezone: string;
}

export interface AuthResponse {
  accessToken: string;
  refreshToken: string;
  expiresIn: number;
  user: User;
}

export interface Transaction {
  id: string;
  userId: string;
  amount: number;
  currency: string;
  category: string;
  description?: string;
  merchant?: string;
  type: 'EXPENSE' | 'INCOME' | 'TRANSFER';
  tags: Record<string, string>;
  createdAt: string;
}

export interface TransactionPage {
  transactions: Transaction[];
  totalCount: number;
  page: number;
  pageSize: number;
  totalPages: number;
}

export interface Budget {
  id: string;
  userId: string;
  category: string;
  limitAmount: number;
  spentAmount: number;
  remainingAmount: number;
  percentageUsed: number;
  period: 'WEEKLY' | 'MONTHLY' | 'YEARLY' | 'CUSTOM';
  startDate: string;
  endDate: string;
  alertThresholdPercent: number;
  status: 'UNDER' | 'WARNING' | 'EXCEEDED';
}

export interface SpendingSummary {
  totalIncome: number;
  totalExpense: number;
  net: number;
  categories: CategorySummary[];
}

export interface CategorySummary {
  category: string;
  total: number;
  count: number;
  percentage: number;
}

export interface MonthData {
  month: string;
  income: number;
  expense: number;
  savings: number;
}

export interface CategorySlice {
  category: string;
  amount: number;
  percentage: number;
}
