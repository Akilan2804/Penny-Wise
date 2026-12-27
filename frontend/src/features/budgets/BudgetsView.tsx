import { useState } from 'react';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { apiFetch } from '../../lib/api';
import { currencySymbol } from '../../lib/platform';
import { useAuth } from '../auth/AuthContext';
import { CheckCircle2, AlertTriangle, XCircle } from 'lucide-react';

interface BudgetItem {
  id: string;
  name: string;
  limit: string;
  spent: string;
  percentUsed: number;
  status: 'ON_TRACK' | 'WARNING' | 'EXCEEDED';
  currency: string;
  visibility: string;
}

export function BudgetsView() {
  const qc = useQueryClient();
  const { user } = useAuth();
  const defaultCurrency = user?.defaultCurrency || 'USD';
  const [name, setName] = useState('');
  const [limit, setLimit] = useState('');

  const { data } = useQuery({
    queryKey: ['budgets'],
    queryFn: () => apiFetch<BudgetItem[]>('/api/v1/budgets'),
  });

  const createMutation = useMutation({
    mutationFn: () =>
      apiFetch('/api/v1/budgets', {
        method: 'POST',
        body: JSON.stringify({ name, limit, currency: defaultCurrency }),
      }),
    onSuccess: () => {
      setName('');
      setLimit('');
      qc.invalidateQueries({ queryKey: ['budgets'] });
    },
  });

  return (
    <div className="space-y-6">
      <h1 className="text-2xl font-semibold tracking-tight">Budgets</h1>

      <form
        onSubmit={(e) => {
          e.preventDefault();
          createMutation.mutate();
        }}
        className="p-4 rounded-[10px] bg-white dark:bg-[#141C25] border border-[#BFC8CC]/40 dark:border-[#2D363E] flex flex-col sm:flex-row gap-3"
      >
        <input
          required
          placeholder="Budget name (e.g. Groceries)"
          value={name}
          onChange={(e) => setName(e.target.value)}
          className="flex-1 min-h-[44px] px-3 rounded-lg border border-[#BFC8CC] dark:border-[#2D363E] bg-transparent text-sm"
        />
        <input
          required
          type="number"
          step="0.01"
          placeholder="Monthly limit"
          value={limit}
          onChange={(e) => setLimit(e.target.value)}
          className="w-full sm:w-40 min-h-[44px] px-3 rounded-lg border border-[#BFC8CC] dark:border-[#2D363E] bg-transparent font-mono tabular-nums text-sm"
        />
        <button
          type="submit"
          disabled={createMutation.isPending}
          className="min-h-[44px] px-4 rounded-lg bg-[#004352] dark:bg-[#90D0E5] text-white dark:text-[#003642] text-sm font-medium disabled:opacity-50"
        >
          {createMutation.isPending ? 'Creating...' : 'Create budget'}
        </button>
      </form>

      {createMutation.isError && (
        <div className="p-3 rounded-lg bg-[#FFDAD5] text-[#930009] text-sm">
          {createMutation.error instanceof Error ? createMutation.error.message : 'Failed to create budget'}
        </div>
      )}

      <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
        {data?.map((b) => (
          <div
            key={b.id}
            className="p-5 rounded-[10px] bg-white dark:bg-[#141C25] border border-[#BFC8CC]/40 dark:border-[#2D363E] space-y-3"
          >
            <div className="flex items-center justify-between">
              <span className="font-semibold">{b.name}</span>
              <span
                className={`inline-flex items-center gap-1 px-2 py-0.5 rounded text-xs font-medium ${
                  b.status === 'EXCEEDED'
                    ? 'bg-[#FFDAD5] text-[#930009]'
                    : b.status === 'WARNING'
                    ? 'bg-[#FFDDBB] text-[#2B1700]'
                    : 'bg-[#D2F4E0] text-[#0B3B24]'
                }`}
              >
                {b.status === 'EXCEEDED' && <XCircle className="w-3.5 h-3.5" />}
                {b.status === 'WARNING' && <AlertTriangle className="w-3.5 h-3.5" />}
                {b.status === 'ON_TRACK' && <CheckCircle2 className="w-3.5 h-3.5" />}
                {b.status.replace('_', ' ')}
              </span>
            </div>
            <div className="h-2 rounded-full bg-[#E6EFFA] dark:bg-[#222B33] overflow-hidden">
              <div
                className="h-full bg-[#004352] dark:bg-[#90D0E5]"
                style={{ width: `${Math.min(100, b.percentUsed)}%` }}
              />
            </div>
            <p className="text-xs font-mono tabular-nums text-[#40484B] dark:text-[#BFC8CC]">
              {currencySymbol(b.currency)}{b.spent} of {currencySymbol(b.currency)}{b.limit} {b.currency} ({b.percentUsed}%)
            </p>
          </div>
        ))}
      </div>
    </div>
  );
}
