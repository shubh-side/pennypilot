import { useState } from 'react';
import { Plus, Search, Filter } from 'lucide-react';
import type { Transaction } from '../types';
import clsx from 'clsx';

const CATEGORIES = [
  'Food & Dining', 'Transport', 'Entertainment', 'Shopping',
  'Utilities', 'Health', 'Education', 'Travel', 'Salary', 'Freelance', 'Other'
];

const DEMO: Transaction[] = [
  { id: '1', userId: '1', amount: 42.50, currency: 'USD', category: 'Food & Dining', description: 'Lunch at Chipotle', type: 'EXPENSE', tags: {}, createdAt: '2026-03-28T12:00:00Z' },
  { id: '2', userId: '1', amount: 5240, currency: 'USD', category: 'Salary', description: 'Monthly salary', type: 'INCOME', tags: {}, createdAt: '2026-03-27T09:00:00Z' },
  { id: '3', userId: '1', amount: 15.99, currency: 'USD', category: 'Entertainment', description: 'Netflix subscription', type: 'EXPENSE', tags: {}, createdAt: '2026-03-26T12:00:00Z' },
  { id: '4', userId: '1', amount: 65.00, currency: 'USD', category: 'Transport', description: 'Gas station fill-up', type: 'EXPENSE', tags: {}, createdAt: '2026-03-25T15:00:00Z' },
  { id: '5', userId: '1', amount: 128.45, currency: 'USD', category: 'Shopping', description: 'Amazon order', merchant: 'Amazon', type: 'EXPENSE', tags: {}, createdAt: '2026-03-24T10:00:00Z' },
  { id: '6', userId: '1', amount: 89.00, currency: 'USD', category: 'Utilities', description: 'Electric bill', type: 'EXPENSE', tags: {}, createdAt: '2026-03-23T08:00:00Z' },
];

export default function TransactionsPage() {
  const [transactions] = useState(DEMO);
  const [showForm, setShowForm] = useState(false);
  const [filterCategory, setFilterCategory] = useState('');
  const [searchQuery, setSearchQuery] = useState('');

  // Form state
  const [amount, setAmount] = useState('');
  const [category, setCategory] = useState('');
  const [description, setDescription] = useState('');
  const [type, setType] = useState('EXPENSE');

  const filtered = transactions.filter((tx) => {
    if (filterCategory && tx.category !== filterCategory) return false;
    if (searchQuery) {
      const q = searchQuery.toLowerCase();
      return (
        tx.description?.toLowerCase().includes(q) ||
        tx.merchant?.toLowerCase().includes(q) ||
        tx.category.toLowerCase().includes(q)
      );
    }
    return true;
  });

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    // TODO: call transactionService.create(...)
    setShowForm(false);
    setAmount('');
    setCategory('');
    setDescription('');
  };

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <h2 className="font-heading text-2xl text-surface-50">Transactions</h2>
          <p className="mt-1 text-sm text-surface-400">Track every dollar in and out</p>
        </div>
        <button onClick={() => setShowForm(!showForm)} className="btn-primary">
          <Plus className="h-4 w-4" aria-hidden="true" /> Add Transaction
        </button>
      </div>

      {/* Add Transaction Form */}
      {showForm && (
        <form onSubmit={handleSubmit} className="card animate-slide-down space-y-4">
          <h3 className="text-lg font-semibold text-surface-100">New Transaction</h3>
          <div className="grid gap-4 sm:grid-cols-2">
            <div>
              <label htmlFor="tx-amount" className="label">Amount</label>
              <input
                id="tx-amount"
                type="number"
                step="0.01"
                min="0.01"
                required
                value={amount}
                onChange={(e) => setAmount(e.target.value)}
                className="input-field"
                placeholder="0.00"
              />
            </div>
            <div>
              <label htmlFor="tx-type" className="label">Type</label>
              <select
                id="tx-type"
                value={type}
                onChange={(e) => setType(e.target.value)}
                className="input-field"
              >
                <option value="EXPENSE">Expense</option>
                <option value="INCOME">Income</option>
              </select>
            </div>
            <div>
              <label htmlFor="tx-category" className="label">Category</label>
              <select
                id="tx-category"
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
              <label htmlFor="tx-desc" className="label">Description</label>
              <input
                id="tx-desc"
                type="text"
                value={description}
                onChange={(e) => setDescription(e.target.value)}
                className="input-field"
                placeholder="What was it for?"
              />
            </div>
          </div>
          <div className="flex gap-3">
            <button type="submit" className="btn-primary">Save</button>
            <button type="button" onClick={() => setShowForm(false)} className="btn-secondary">Cancel</button>
          </div>
        </form>
      )}

      {/* Filters */}
      <div className="flex flex-wrap gap-3">
        <div className="relative flex-1 min-w-[200px]">
          <Search className="absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-surface-400" aria-hidden="true" />
          <input
            type="search"
            placeholder="Search transactions..."
            value={searchQuery}
            onChange={(e) => setSearchQuery(e.target.value)}
            className="input-field pl-9"
            aria-label="Search transactions"
          />
        </div>
        <div className="relative">
          <Filter className="absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-surface-400" aria-hidden="true" />
          <select
            value={filterCategory}
            onChange={(e) => setFilterCategory(e.target.value)}
            className="input-field pl-9 pr-8"
            aria-label="Filter by category"
          >
            <option value="">All categories</option>
            {CATEGORIES.map((c) => (
              <option key={c} value={c}>{c}</option>
            ))}
          </select>
        </div>
      </div>

      {/* Transaction List */}
      <div className="card overflow-hidden p-0">
        <table className="w-full">
          <thead>
            <tr className="border-b border-surface-800 text-left text-xs font-medium uppercase tracking-wider text-surface-400">
              <th className="px-6 py-3">Description</th>
              <th className="px-6 py-3">Category</th>
              <th className="px-6 py-3">Date</th>
              <th className="px-6 py-3 text-right">Amount</th>
            </tr>
          </thead>
          <tbody className="divide-y divide-surface-800">
            {filtered.map((tx) => (
              <tr key={tx.id} className="transition-colors hover:bg-surface-800/50">
                <td className="px-6 py-4 text-sm text-surface-200">
                  {tx.description || tx.merchant || 'No description'}
                </td>
                <td className="px-6 py-4">
                  <span className="rounded-full bg-surface-800 px-2.5 py-0.5 text-xs font-medium text-surface-300">
                    {tx.category}
                  </span>
                </td>
                <td className="px-6 py-4 text-sm text-surface-400">
                  {new Date(tx.createdAt).toLocaleDateString()}
                </td>
                <td className={clsx(
                  'px-6 py-4 text-right font-mono text-sm font-medium',
                  tx.type === 'INCOME' ? 'text-green-400' : 'text-red-400'
                )}>
                  {tx.type === 'INCOME' ? '+' : '-'}${tx.amount.toFixed(2)}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
        {filtered.length === 0 && (
          <div className="flex h-32 items-center justify-center text-surface-400">
            No transactions found
          </div>
        )}
      </div>
    </div>
  );
}
