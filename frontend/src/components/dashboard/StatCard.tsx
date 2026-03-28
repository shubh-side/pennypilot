import { TrendingUp, TrendingDown, Wallet, PiggyBank } from 'lucide-react';
import clsx from 'clsx';

interface StatCardProps {
  title: string;
  value: string;
  change?: string;
  changeType?: 'positive' | 'negative' | 'neutral';
  icon: 'income' | 'expense' | 'balance' | 'savings';
}

const icons = {
  income: TrendingUp,
  expense: TrendingDown,
  balance: Wallet,
  savings: PiggyBank,
};

const iconColors = {
  income: 'bg-green-500/10 text-green-400',
  expense: 'bg-red-500/10 text-red-400',
  balance: 'bg-primary-500/10 text-primary-400',
  savings: 'bg-accent-500/10 text-accent-400',
};

export default function StatCard({ title, value, change, changeType = 'neutral', icon }: StatCardProps) {
  const Icon = icons[icon];

  return (
    <div className="card animate-fade-in">
      <div className="flex items-center justify-between">
        <div>
          <p className="text-sm text-surface-400">{title}</p>
          <p className="mt-1 font-mono text-2xl font-semibold text-surface-50">{value}</p>
          {change && (
            <p
              className={clsx(
                'mt-1 text-xs font-medium',
                changeType === 'positive' && 'text-green-400',
                changeType === 'negative' && 'text-red-400',
                changeType === 'neutral' && 'text-surface-400'
              )}
            >
              {change}
            </p>
          )}
        </div>
        <div className={clsx('rounded-xl p-3', iconColors[icon])}>
          <Icon className="h-6 w-6" aria-hidden="true" />
        </div>
      </div>
    </div>
  );
}
