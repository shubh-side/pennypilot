import { useState } from 'react';
import { Plus, Trash2 } from 'lucide-react';
import type { Budget } from '../types';
import clsx from 'clsx';

const CATEGORIES = [
  'Food & Dining', 'Transport', 'Entertainment', 'Shopping',
  'Utilities', 'Health', 'Education', 'Travel', 'Other'
];

const DEMO_BUDGETS: Budget[] = [
  { id: '1', userId: '1', category: 'Food & Dining', limitAmount: 1000, spentAmount: 920, remainingAmount: 80, percentageUsed: 92, period: 'MONTHLY', startDate: '2026-03-01', endDate: '2026-03-31', alertThresholdPercent: 80, status: 'WARNING' },
  { id: '2', userId: '1', category: 'Transport', limitAmount: 600, spentAmount: 540, remainingAmount: 60, percentageUsed: 90, period: 'MONTHLY', startDate: '2026-03-01', endDate: '2026-03-31', alertThresholdPercent: 80, status: 'WARNING' },
  { id: '3', userId: '1', category: 'Entertainment', limitAmount: 500, spentAmount: 380, remainingAmount: 120, percentageUsed: 76, period: 'MONTHLY', startDate: '2026-03-01', endDate: '2026-03-31', alertThresholdPercent: 80, status: 'UNDER' },
  { id: '4', userId: '1', category: 'Shopping', limitAmount: 600, spentAmount: 620, remainingAmount: 0, percentageUsed: 103, period: 'MONTHLY', startDate: '2026-03-01', endDate: '2026-03-31', alertThresholdPercent: 80, status: 'EXCEEDED' },
];

export default function BudgetsPage() {
  const [budgets] = useState(DEMO_BUDGETS);
  const [showForm, setShowForm] = useState(false);
  const [category, setCategory] = useState('');
  const [limitAmount, setLimitAmount] = useState('');
  const [period, setPeriod] = useState('MONTHLY');

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    // TODO: call budgetService.create(...)
    setShowForm(false);
    setCategory('');
    setLimitAmount('');
  };

  const totalBudget = budgets.reduce((sum, b) => sum + b.limitAmount, 0);
  const totalSpent = budgets.reduce((sum, b) => sum + b.spentAmount, 0);

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <h2 className="font-heading text-2xl text-surface-50">Budgets</h2>
          <p className="mt-1 text-sm text-surface-400">
            ${totalSpent.toFixed(0)} spent of ${totalBudget.toFixed(0)} total budget
          </p>
        </div>
        <button onClick={() => setShowForm(!showForm)} className="btn-primary">
          <Plus className="h-4 w-4" aria-hidden="true" /> New Budget
        </button>
      </div>

      {showForm && (
        <form onSubmit={handleSubmit} className="card animate-slide-down space-y-4">
          <h3 className="text-lg font-semibold text-surface-100">Create Budget</h3>
          <div className="grid gap-4 sm:grid-cols-3">
            <div>
              <label htmlFor="budget-cat" className="label">Category</label>
              <select
                id="budget-cat"
                required
                value={category}
                onChange={(e) => setCategory(e.target.value)}
                className="input-field"
              >
                <option value="">Select category</option>
                {CATEGORIES.map((c) => (
                  <option key={c} value={c}>{c}</option>
                ))}
              </select>
            </div>
            <div>
              <label htmlFor="budget-amount" className="label">Monthly Limit ($)</label>
              <input
                id="budget-amount"
                type="number"
                step="1"
                min="1"
                required
                value={limitAmount}
                onChange={(e) => setLimitAmount(e.target.value)}
                className="input-field"
                placeholder="500"
              />
            </div>
            <div>
              <label htmlFor="budget-period" className="label">Period</label>
              <select
                id="budget-period"
                value={period}
                onChange={(e) => setPeriod(e.target.value)}
                className="input-field"
              >
                <option value="WEEKLY">Weekly</option>
                <option value="MONTHLY">Monthly</option>
                <option value="YEARLY">Yearly</option>
              </select>
            </div>
          </div>
          <div className="flex gap-3">
            <button type="submit" className="btn-primary">Create Budget</button>
            <button type="button" onClick={() => setShowForm(false)} className="btn-secondary">Cancel</button>
          </div>
        </form>
      )}

      <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
        {budgets.map((budget) => {
          const pct = Math.min(budget.percentageUsed, 100);
          return (
            <div key={budget.id} className="card animate-fade-in">
              <div className="mb-3 flex items-center justify-between">
                <h3 className="font-medium text-surface-100">{budget.category}</h3>
                <div className="flex items-center gap-2">
                  <span
                    className={clsx(
                      'rounded-full px-2 py-0.5 text-xs font-medium',
                      budget.status === 'EXCEEDED' && 'bg-red-500/10 text-red-400',
                      budget.status === 'WARNING' && 'bg-yellow-500/10 text-yellow-400',
                      budget.status === 'UNDER' && 'bg-green-500/10 text-green-400'
                    )}
                  >
                    {budget.status}
                  </span>
                  <button
                    className="rounded p-1 text-surface-500 hover:bg-surface-800 hover:text-red-400 transition-colors cursor-pointer"
                    aria-label={`Delete ${budget.category} budget`}
                  >
                    <Trash2 className="h-4 w-4" />
                  </button>
                </div>
              </div>

              <div className="mb-2 flex items-baseline justify-between">
                <span className="font-mono text-2xl font-semibold text-surface-50">
                  ${budget.spentAmount.toFixed(0)}
                </span>
                <span className="text-sm text-surface-400">of ${budget.limitAmount.toFixed(0)}</span>
              </div>

              <div className="h-2 overflow-hidden rounded-full bg-surface-800">
                <div
                  className={clsx(
                    'h-full rounded-full transition-all duration-500',
                    budget.status === 'EXCEEDED' && 'bg-red-500',
                    budget.status === 'WARNING' && 'bg-yellow-500',
                    budget.status === 'UNDER' && 'bg-green-500'
                  )}
                  style={{ width: `${pct}%` }}
                  role="progressbar"
                  aria-valuenow={pct}
                  aria-valuemin={0}
                  aria-valuemax={100}
                  aria-label={`${budget.percentageUsed.toFixed(0)}% used`}
                />
              </div>

              <div className="mt-2 flex justify-between text-xs text-surface-500">
                <span>{budget.percentageUsed.toFixed(1)}% used</span>
                <span>${budget.remainingAmount.toFixed(0)} left</span>
              </div>
              <p className="mt-1 text-2xs text-surface-600 capitalize">{budget.period.toLowerCase()}</p>
            </div>
          );
        })}
      </div>
    </div>
  );
}
