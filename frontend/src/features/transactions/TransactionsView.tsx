import { useState } from 'react';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { apiFetch } from '../../lib/api';
import { Lock, Users, Trash2, Search } from 'lucide-react';

export interface TransactionItem {
  id: string;
  type: string;
  amount: string;
  currency: string;
  title: string;
  occurredAt: string;
  visibility: string;
}

export function TransactionsView({
  showAddModal,
  setShowAddModal,
  activeWorkspaceId,
}: {
  showAddModal: boolean;
  setShowAddModal: (v: boolean) => void;
  activeWorkspaceId: string | null;
}) {
  const qc = useQueryClient();
  const [search, setSearch] = useState('');
  const [title, setTitle] = useState('');
  const [amount, setAmount] = useState('');
  const [type, setType] = useState('EXPENSE');
  const [visibility, setVisibility] = useState<'PRIVATE' | 'SHARED'>('PRIVATE');

  const { data } = useQuery({
    queryKey: ['transactions', search],
    queryFn: () =>
      apiFetch<{ items: TransactionItem[] }>(
        `/api/v1/transactions${search ? `?search=${encodeURIComponent(search)}` : ''}`
      ),
  });

  const { data: recurring } = useQuery({
    queryKey: ['recurring-rules'],
    queryFn: () =>
      apiFetch<{ id: string; title: string; amount: string; frequency: string; nextRunAt: string }[]>(
        '/api/v1/recurring-rules'
      ),
  });

  const createMutation = useMutation({
    mutationFn: () =>
      apiFetch('/api/v1/transactions', {
        method: 'POST',
        body: JSON.stringify({
          type,
          amount,
          currency: 'USD',
          title,
          workspaceId: visibility === 'SHARED' ? activeWorkspaceId : null,
          visibility,
        }),
      }),
    onSuccess: () => {
      setTitle('');
      setAmount('');
      setShowAddModal(false);
      qc.invalidateQueries({ queryKey: ['transactions'] });
      qc.invalidateQueries({ queryKey: ['insights-summary'] });
      qc.invalidateQueries({ queryKey: ['budgets'] });
    },
  });

  const deleteMutation = useMutation({
    mutationFn: (id: string) => apiFetch(`/api/v1/transactions/${id}`, { method: 'DELETE' }),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ['transactions'] });
      qc.invalidateQueries({ queryKey: ['insights-summary'] });
    },
  });

  const toggleShareMutation = useMutation({
    mutationFn: (tx: TransactionItem) =>
      tx.visibility === 'SHARED'
        ? apiFetch(`/api/v1/shares/TRANSACTION/${tx.id}`, { method: 'DELETE' })
        : apiFetch('/api/v1/shares', {
            method: 'POST',
            body: JSON.stringify({
              entityType: 'TRANSACTION',
              entityId: tx.id,
              workspaceId: activeWorkspaceId,
            }),
          }),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ['transactions'] });
      qc.invalidateQueries({ queryKey: ['insights-summary'] });
    },
  });

  return (
    <div className="space-y-4">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <h1 className="text-2xl font-semibold tracking-tight">Transactions</h1>
        <button
          onClick={() => setShowAddModal(true)}
          className="min-h-[44px] px-4 rounded-lg bg-[#004352] dark:bg-[#90D0E5] text-white dark:text-[#003642] text-sm font-medium"
        >
          + Add transaction
        </button>
      </div>

      <div className="relative">
        <Search className="w-4 h-4 absolute left-3 top-3.5 opacity-50" />
        <input
          value={search}
          onChange={(e) => setSearch(e.target.value)}
          placeholder="Search transactions..."
          className="w-full min-h-[44px] pl-9 pr-3 rounded-lg bg-white dark:bg-[#141C25] border border-[#BFC8CC]/50 dark:border-[#2D363E] text-sm"
        />
      </div>

      <div className="rounded-[10px] bg-white dark:bg-[#141C25] border border-[#BFC8CC]/40 dark:border-[#2D363E] divide-y divide-[#BFC8CC]/30 dark:divide-[#2D363E]">
        {data?.items.length ? (
          data.items.map((tx) => (
            <div key={tx.id} className="p-4 flex items-center justify-between gap-3">
              <div>
                <p className="font-medium text-sm">{tx.title}</p>
                <div className="flex items-center gap-2 mt-1 text-xs text-[#40484B] dark:text-[#BFC8CC]">
                  <span>{new Date(tx.occurredAt).toLocaleDateString()}</span>
                  <span className="inline-flex items-center gap-1 px-1.5 py-0.5 rounded bg-[#ECF4FF] dark:bg-[#182029]">
                    {tx.visibility === 'SHARED' ? <Users className="w-3 h-3" /> : <Lock className="w-3 h-3" />}
                    {tx.visibility}
                  </span>
                </div>
              </div>
              <div className="flex items-center gap-3">
                <span
                  className={`font-mono tabular-nums font-semibold text-sm ${
                    tx.type === 'INCOME' ? 'text-[#1B6B46] dark:text-[#D2F4E0]' : ''
                  }`}
                >
                  {tx.type === 'INCOME' ? '+' : '−'}${tx.amount} {tx.currency}
                </span>
                {(activeWorkspaceId || tx.visibility === 'SHARED') && (
                  <button
                    onClick={() => toggleShareMutation.mutate(tx)}
                    className="min-h-[44px] px-2.5 rounded-lg text-xs bg-[#ECF4FF] dark:bg-[#182029]"
                  >
                    {tx.visibility === 'SHARED' ? 'Make Private' : 'Share'}
                  </button>
                )}
                <button
                  onClick={() => deleteMutation.mutate(tx.id)}
                  aria-label="Delete transaction"
                  className="min-h-[44px] min-w-[44px] flex items-center justify-center rounded-lg hover:bg-[#FFDAD5] hover:text-[#930009]"
                >
                  <Trash2 className="w-4 h-4" />
                </button>
              </div>
            </div>
          ))
        ) : (
          <div className="p-8 text-center text-sm opacity-70">No transactions yet. Add your first one!</div>
        )}
      </div>

      {recurring && recurring.length > 0 && (
        <div className="p-4 rounded-[10px] bg-white dark:bg-[#141C25] border border-[#BFC8CC]/40 dark:border-[#2D363E] space-y-2">
          <h2 className="text-sm font-semibold">Recurring Rules</h2>
          {recurring.map((r) => (
            <div key={r.id} className="text-xs flex justify-between">
              <span>{r.title} ({r.frequency})</span>
              <span className="font-mono tabular-nums">${r.amount} · Next {r.nextRunAt}</span>
            </div>
          ))}
        </div>
      )}

      {showAddModal && (
        <div className="fixed inset-0 z-50 bg-black/40 flex items-end sm:items-center justify-center p-0 sm:p-4">
          <form
            onSubmit={(e) => {
              e.preventDefault();
              createMutation.mutate();
            }}
            className="w-full sm:max-w-md rounded-t-2xl sm:rounded-[10px] bg-white dark:bg-[#141C25] p-6 space-y-4"
          >
            <h2 className="text-lg font-semibold">Fast Entry</h2>
            <div className="grid grid-cols-2 gap-2">
              {(['EXPENSE', 'INCOME'] as const).map((t) => (
                <button
                  key={t}
                  type="button"
                  onClick={() => setType(t)}
                  className={`min-h-[44px] rounded-lg text-sm font-medium border ${
                    type === t
                      ? 'bg-[#004352] text-white border-[#004352]'
                      : 'border-[#BFC8CC] dark:border-[#2D363E]'
                  }`}
                >
                  {t}
                </button>
              ))}
            </div>
            <input
              type="text"
              required
              placeholder="Title (e.g. Trader Joe's)"
              value={title}
              onChange={(e) => setTitle(e.target.value)}
              className="w-full min-h-[44px] px-3 rounded-lg border border-[#BFC8CC] dark:border-[#2D363E] bg-transparent text-sm"
            />
            <input
              type="number"
              step="0.01"
              min="0.01"
              required
              placeholder="Amount (e.g. 42.50)"
              value={amount}
              onChange={(e) => setAmount(e.target.value)}
              className="w-full min-h-[44px] px-3 rounded-lg border border-[#BFC8CC] dark:border-[#2D363E] bg-transparent font-mono tabular-nums text-sm"
            />
            <div className="flex items-center justify-between text-sm">
              <span>Visibility</span>
              <button
                type="button"
                onClick={() => setVisibility(visibility === 'PRIVATE' ? 'SHARED' : 'PRIVATE')}
                disabled={!activeWorkspaceId}
                className="min-h-[44px] px-3 rounded-lg bg-[#ECF4FF] dark:bg-[#182029] flex items-center gap-2 disabled:opacity-50"
              >
                {visibility === 'SHARED' ? <Users className="w-4 h-4" /> : <Lock className="w-4 h-4" />}
                {visibility}
              </button>
            </div>
            <div className="flex gap-2 pt-2">
              <button
                type="button"
                onClick={() => setShowAddModal(false)}
                className="flex-1 min-h-[44px] rounded-lg border border-[#BFC8CC] dark:border-[#2D363E] text-sm"
              >
                Cancel
              </button>
              <button
                type="submit"
                disabled={createMutation.isPending}
                className="flex-1 min-h-[44px] rounded-lg bg-[#004352] dark:bg-[#90D0E5] text-white dark:text-[#003642] text-sm font-medium"
              >
                Save
              </button>
            </div>
          </form>
        </div>
      )}
    </div>
  );
}
