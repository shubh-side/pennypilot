import { PieChart, Pie, Cell, ResponsiveContainer, Tooltip, Legend } from 'recharts';
import type { CategorySlice } from '../../types';

interface CategoryPieChartProps {
  data: CategorySlice[];
}

const COLORS = ['#3b82f6', '#10b981', '#f59e0b', '#ef4444', '#8b5cf6', '#ec4899', '#06b6d4', '#f97316'];

export default function CategoryPieChart({ data }: CategoryPieChartProps) {
  return (
    <div className="card">
      <h3 className="mb-4 text-lg font-semibold text-surface-100">Spending by Category</h3>
      {data.length === 0 ? (
        <div className="flex h-64 items-center justify-center text-surface-400">
          <p>No spending data yet.</p>
        </div>
      ) : (
        <ResponsiveContainer width="100%" height={320}>
          <PieChart>
            <Pie
              data={data}
              cx="50%"
              cy="50%"
              innerRadius={70}
              outerRadius={110}
              paddingAngle={3}
              dataKey="amount"
              nameKey="category"
            >
              {data.map((_entry, index) => (
                <Cell key={`cell-${index}`} fill={COLORS[index % COLORS.length]} />
              ))}
            </Pie>
            <Tooltip
              contentStyle={{
                backgroundColor: '#1e293b',
                border: '1px solid #334155',
                borderRadius: '8px',
                color: '#f1f5f9',
              }}
              formatter={(value: number) => [`$${value.toFixed(2)}`, '']}
            />
            <Legend
              wrapperStyle={{ color: '#94a3b8', fontSize: 12 }}
              formatter={(value) => <span className="text-surface-300">{value}</span>}
            />
          </PieChart>
        </ResponsiveContainer>
      )}
    </div>
  );
}
