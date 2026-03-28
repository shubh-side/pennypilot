import type { Budget } from '../../types';
import clsx from 'clsx';

interface BudgetProgressProps {
  budgets: Budget[];
}

export default function BudgetProgress({ budgets }: BudgetProgressProps) {
  return (
    <div className="card">
      <h3 className="mb-4 text-lg font-semibold text-surface-100">Budget Status</h3>
      {budgets.length === 0 ? (
        <div className="flex h-32 items-center justify-center text-surface-400">
          <p>No budgets set. Create one to start tracking!</p>
        </div>
      ) : (
        <div className="space-y-4">
          {budgets.map((budget) => {
            const pct = Math.min(budget.percentageUsed, 100);
            return (
              <div key={budget.id}>
                <div className="mb-1.5 flex items-center justify-between text-sm">
                  <span className="font-medium text-surface-200">{budget.category}</span>
                  <span className="font-mono text-surface-400">
                    ${budget.spentAmount.toFixed(0)} / ${budget.limitAmount.toFixed(0)}
                  </span>
                </div>
                <div className="h-2.5 overflow-hidden rounded-full bg-surface-800">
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
                    aria-label={`${budget.category} budget: ${pct.toFixed(0)}% used`}
                  />
                </div>
                <p className="mt-1 text-xs text-surface-500">
                  {budget.percentageUsed.toFixed(1)}% used &middot; ${budget.remainingAmount.toFixed(0)} remaining
                </p>
              </div>
            );
          })}
        </div>
      )}
    </div>
  );
}
