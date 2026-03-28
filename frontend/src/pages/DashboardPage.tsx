import { useState, useEffect } from 'react';
import StatCard from '../components/dashboard/StatCard';
import SpendingChart from '../components/dashboard/SpendingChart';
import CategoryPieChart from '../components/dashboard/CategoryPieChart';
import BudgetProgress from '../components/dashboard/BudgetProgress';
import RecentTransactions from '../components/dashboard/RecentTransactions';
import type { Transaction, Budget, MonthData, CategorySlice } from '../types';

// Demo data for initial render — will be replaced by API calls
const DEMO_STATS = { income: 5240, expense: 3180, balance: 2060, savings: 890 };
const DEMO_MONTHLY: MonthData[] = [
  { month: 'Oct', income: 4800, expense: 3200, savings: 1600 },
  { month: 'Nov', income: 5100, expense: 2900, savings: 2200 },
  { month: 'Dec', income: 5400, expense: 4100, savings: 1300 },
  { month: 'Jan', income: 5000, expense: 3400, savings: 1600 },
  { month: 'Feb', income: 4900, expense: 3100, savings: 1800 },
  { month: 'Mar', income: 5240, expense: 3180, savings: 2060 },
];
const DEMO_CATEGORIES: CategorySlice[] = [
  { category: 'Food & Dining', amount: 920, percentage: 29 },
  { category: 'Transport', amount: 540, percentage: 17 },
  { category: 'Entertainment', amount: 380, percentage: 12 },
  { category: 'Shopping', amount: 620, percentage: 19 },
  { category: 'Utilities', amount: 440, percentage: 14 },
  { category: 'Other', amount: 280, percentage: 9 },
];
const DEMO_BUDGETS: Budget[] = [
  { id: '1', userId: '1', category: 'Food & Dining', limitAmount: 1000, spentAmount: 920, remainingAmount: 80, percentageUsed: 92, period: 'MONTHLY', startDate: '', endDate: '', alertThresholdPercent: 80, status: 'WARNING' },
  { id: '2', userId: '1', category: 'Transport', limitAmount: 600, spentAmount: 540, remainingAmount: 60, percentageUsed: 90, period: 'MONTHLY', startDate: '', endDate: '', alertThresholdPercent: 80, status: 'WARNING' },
  { id: '3', userId: '1', category: 'Entertainment', limitAmount: 500, spentAmount: 380, remainingAmount: 120, percentageUsed: 76, period: 'MONTHLY', startDate: '', endDate: '', alertThresholdPercent: 80, status: 'UNDER' },
  { id: '4', userId: '1', category: 'Shopping', limitAmount: 600, spentAmount: 620, remainingAmount: 0, percentageUsed: 103, period: 'MONTHLY', startDate: '', endDate: '', alertThresholdPercent: 80, status: 'EXCEEDED' },
];
const DEMO_TRANSACTIONS: Transaction[] = [
  { id: '1', userId: '1', amount: 42.50, currency: 'USD', category: 'Food & Dining', description: 'Dinner at Olive Garden', type: 'EXPENSE', tags: {}, createdAt: '2026-03-28T18:00:00Z' },
  { id: '2', userId: '1', amount: 5240, currency: 'USD', category: 'Salary', description: 'Monthly salary', type: 'INCOME', tags: {}, createdAt: '2026-03-27T09:00:00Z' },
  { id: '3', userId: '1', amount: 15.99, currency: 'USD', category: 'Entertainment', description: 'Netflix', type: 'EXPENSE', tags: {}, createdAt: '2026-03-26T12:00:00Z' },
  { id: '4', userId: '1', amount: 65.00, currency: 'USD', category: 'Transport', description: 'Gas station', type: 'EXPENSE', tags: {}, createdAt: '2026-03-25T15:00:00Z' },
  { id: '5', userId: '1', amount: 128.45, currency: 'USD', category: 'Shopping', description: 'Amazon order', merchant: 'Amazon', type: 'EXPENSE', tags: {}, createdAt: '2026-03-24T10:00:00Z' },
];

export default function DashboardPage() {
  const [stats] = useState(DEMO_STATS);
  const [monthly] = useState(DEMO_MONTHLY);
  const [categories] = useState(DEMO_CATEGORIES);
  const [budgets] = useState(DEMO_BUDGETS);
  const [transactions] = useState(DEMO_TRANSACTIONS);

  // TODO: Replace demo data with API calls
  useEffect(() => {
    // transactionService.summary(...)
    // analyticsService.monthly(6)
    // analyticsService.categories(...)
    // budgetService.list()
    // transactionService.list({ pageSize: 8 })
  }, []);

  const formatCurrency = (amount: number) =>
    new Intl.NumberFormat('en-US', { style: 'currency', currency: 'USD' }).format(amount);

  return (
    <div className="space-y-6">
      <div>
        <h2 className="font-heading text-2xl text-surface-50">Dashboard</h2>
        <p className="mt-1 text-sm text-surface-400">Your financial overview at a glance</p>
      </div>

      {/* Stats Grid */}
      <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
        <StatCard title="Income" value={formatCurrency(stats.income)} change="+8.2% from last month" changeType="positive" icon="income" />
        <StatCard title="Expenses" value={formatCurrency(stats.expense)} change="+2.4% from last month" changeType="negative" icon="expense" />
        <StatCard title="Balance" value={formatCurrency(stats.balance)} change="+12.1% from last month" changeType="positive" icon="balance" />
        <StatCard title="Savings" value={formatCurrency(stats.savings)} change="-5.3% from last month" changeType="negative" icon="savings" />
      </div>

      {/* Charts Row */}
      <div className="grid gap-6 lg:grid-cols-2">
        <SpendingChart data={monthly} />
        <CategoryPieChart data={categories} />
      </div>

      {/* Bottom Row */}
      <div className="grid gap-6 lg:grid-cols-2">
        <BudgetProgress budgets={budgets} />
        <RecentTransactions transactions={transactions} />
      </div>
    </div>
  );
}
