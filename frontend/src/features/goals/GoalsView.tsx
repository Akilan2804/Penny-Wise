import { useState } from 'react';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { apiFetch } from '../../lib/api';
import { currencySymbol } from '../../lib/platform';
import { useAuth } from '../auth/AuthContext';

interface GoalItem {
  id: string;
  name: string;
  target: string;
  current: string;
  percentComplete: number;
  currency: string;
}

export function GoalsView() {
  const qc = useQueryClient();
  const { user } = useAuth();
  const defaultCurrency = user?.defaultCurrency || 'USD';
  const [name, setName] = useState('');
  const [target, setTarget] = useState('');

  const { data } = useQuery({
    queryKey: ['goals'],
    queryFn: () => apiFetch<GoalItem[]>('/api/v1/goals'),
  });

  const createMutation = useMutation({
    mutationFn: () =>
      apiFetch('/api/v1/goals', {
        method: 'POST',
        body: JSON.stringify({ name, target, currency: defaultCurrency }),
      }),
    onSuccess: () => {
      setName('');
      setTarget('');
      qc.invalidateQueries({ queryKey: ['goals'] });
    },
  });

  const contributeMutation = useMutation({
    mutationFn: ({ id, amount }: { id: string; amount: string }) =>
      apiFetch(`/api/v1/goals/${id}/contributions`, {
        method: 'POST',
        body: JSON.stringify({ amount }),
      }),
    onSuccess: () => qc.invalidateQueries({ queryKey: ['goals'] }),
  });

  return (
    <div className="space-y-6">
      <h1 className="text-2xl font-semibold tracking-tight">Savings Goals</h1>

      <form
        onSubmit={(e) => {
          e.preventDefault();
          createMutation.mutate();
        }}
        className="p-4 rounded-[10px] bg-white dark:bg-[#141C25] border border-[#BFC8CC]/40 dark:border-[#2D363E] flex flex-col sm:flex-row gap-3"
      >
        <input
          required
          placeholder="Goal name (e.g. Emergency Fund)"
          value={name}
          onChange={(e) => setName(e.target.value)}
          className="flex-1 min-h-[44px] px-3 rounded-lg border border-[#BFC8CC] dark:border-[#2D363E] bg-transparent text-sm"
        />
        <input
          required
          type="number"
          step="0.01"
          placeholder="Target amount"
          value={target}
          onChange={(e) => setTarget(e.target.value)}
          className="w-full sm:w-40 min-h-[44px] px-3 rounded-lg border border-[#BFC8CC] dark:border-[#2D363E] bg-transparent font-mono tabular-nums text-sm"
        />
        <button
          type="submit"
          disabled={createMutation.isPending}
          className="min-h-[44px] px-4 rounded-lg bg-[#004352] dark:bg-[#90D0E5] text-white dark:text-[#003642] text-sm font-medium disabled:opacity-50"
        >
          {createMutation.isPending ? 'Creating...' : 'Create goal'}
        </button>
      </form>

      {createMutation.isError && (
        <div className="p-3 rounded-lg bg-[#FFDAD5] text-[#930009] text-sm">
          {createMutation.error instanceof Error ? createMutation.error.message : 'Failed to create goal'}
        </div>
      )}

      <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
        {data?.map((g) => (
          <div
            key={g.id}
            className="p-5 rounded-[10px] bg-white dark:bg-[#141C25] border border-[#BFC8CC]/40 dark:border-[#2D363E] space-y-3"
          >
            <div className="flex items-center justify-between">
              <span className="font-semibold">{g.name}</span>
              <span className="text-xs font-mono tabular-nums">{g.percentComplete}%</span>
            </div>
            <div className="h-2 rounded-full bg-[#E6EFFA] dark:bg-[#222B33] overflow-hidden">
              <div
                className="h-full bg-[#1B6B46]"
                style={{ width: `${Math.min(100, g.percentComplete)}%` }}
              />
            </div>
            <div className="flex items-center justify-between">
              <span className="text-xs font-mono tabular-nums text-[#40484B] dark:text-[#BFC8CC]">
                {currencySymbol(g.currency)}{g.current} / {currencySymbol(g.currency)}{g.target} {g.currency}
              </span>
              <button
                onClick={() => contributeMutation.mutate({ id: g.id, amount: '50.00' })}
                className="min-h-[44px] px-3 rounded-lg bg-[#ECF4FF] dark:bg-[#182029] text-xs font-medium"
              >
                +{currencySymbol(g.currency)}50.00
              </button>
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}
