import type { Transaction } from '../../types';
import clsx from 'clsx';
import { ArrowUpRight, ArrowDownLeft } from 'lucide-react';

interface RecentTransactionsProps {
  transactions: Transaction[];
}

export default function RecentTransactions({ transactions }: RecentTransactionsProps) {
  return (
    <div className="card">
      <h3 className="mb-4 text-lg font-semibold text-surface-100">Recent Transactions</h3>
      {transactions.length === 0 ? (
        <div className="flex h-32 items-center justify-center text-surface-400">
          <p>No transactions yet. Add your first expense!</p>
        </div>
      ) : (
        <div className="divide-y divide-surface-800">
          {transactions.slice(0, 8).map((tx) => (
            <div key={tx.id} className="flex items-center justify-between py-3">
              <div className="flex items-center gap-3">
                <div
                  className={clsx(
                    'flex h-9 w-9 items-center justify-center rounded-lg',
                    tx.type === 'INCOME' ? 'bg-green-500/10' : 'bg-red-500/10'
                  )}
                >
                  {tx.type === 'INCOME' ? (
                    <ArrowDownLeft className="h-4 w-4 text-green-400" aria-hidden="true" />
                  ) : (
                    <ArrowUpRight className="h-4 w-4 text-red-400" aria-hidden="true" />
                  )}
                </div>
                <div>
                  <p className="text-sm font-medium text-surface-200">
                    {tx.description || tx.merchant || tx.category}
                  </p>
                  <p className="text-xs text-surface-500">{tx.category}</p>
                </div>
              </div>
              <span
                className={clsx(
                  'font-mono text-sm font-medium',
                  tx.type === 'INCOME' ? 'text-green-400' : 'text-red-400'
                )}
              >
                {tx.type === 'INCOME' ? '+' : '-'}${tx.amount.toFixed(2)}
              </span>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
