import { useState } from 'react';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { apiFetch } from '../../lib/api';
import { currencySymbol } from '../../lib/platform';
import { useAuth } from '../auth/AuthContext';
import { Lock, Users, Trash2, Search, RotateCcw, Pencil, Upload, Paperclip } from 'lucide-react';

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
  const { user } = useAuth();
  const defaultCurrency = user?.defaultCurrency || 'USD';
  const [search, setSearch] = useState('');
  const [showDeleted, setShowDeleted] = useState(false);
  const [editingTx, setEditingTx] = useState<TransactionItem | null>(null);
  const [title, setTitle] = useState('');
  const [amount, setAmount] = useState('');
  const [type, setType] = useState('EXPENSE');
  const [visibility, setVisibility] = useState<'PRIVATE' | 'SHARED'>('PRIVATE');
  const [recTitle, setRecTitle] = useState('');
  const [recAmount, setRecAmount] = useState('');

  const { data } = useQuery({
    queryKey: ['transactions', search, showDeleted],
    queryFn: () =>
      apiFetch<{ items: TransactionItem[] }>(
        `/api/v1/transactions?includeDeleted=${showDeleted}${search ? `&search=${encodeURIComponent(search)}` : ''}`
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
          currency: defaultCurrency,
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
      qc.invalidateQueries({ queryKey: ['insights-trends'] });
      qc.invalidateQueries({ queryKey: ['insights-categories'] });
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

  const restoreMutation = useMutation({
    mutationFn: (id: string) => apiFetch(`/api/v1/transactions/${id}/restore`, { method: 'POST' }),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ['transactions'] });
      qc.invalidateQueries({ queryKey: ['insights-summary'] });
    },
  });

  const editMutation = useMutation({
    mutationFn: (tx: TransactionItem) =>
      apiFetch(`/api/v1/transactions/${tx.id}`, {
        method: 'PATCH',
        body: JSON.stringify({ title: tx.title, amount: tx.amount }),
      }),
    onSuccess: () => {
      setEditingTx(null);
      qc.invalidateQueries({ queryKey: ['transactions'] });
      qc.invalidateQueries({ queryKey: ['insights-summary'] });
    },
  });

  const createRecurringMutation = useMutation({
    mutationFn: () =>
      apiFetch('/api/v1/recurring-rules', {
        method: 'POST',
        body: JSON.stringify({ title: recTitle, amount: recAmount, type: 'EXPENSE', frequency: 'MONTHLY' }),
      }),
    onSuccess: () => {
      setRecTitle('');
      setRecAmount('');
      qc.invalidateQueries({ queryKey: ['recurring-rules'] });
    },
  });

  const deleteRecurringMutation = useMutation({
    mutationFn: (id: string) => apiFetch(`/api/v1/recurring-rules/${id}`, { method: 'DELETE' }),
    onSuccess: () => qc.invalidateQueries({ queryKey: ['recurring-rules'] }),
  });

  const handleCsvImport = async (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (!file) return;
    const text = await file.text();
    const lines = text.split(/\r?\n/).filter(Boolean).slice(1);
    const rows = lines
      .map((line) => {
        const [csvTitle, csvAmount, csvType] = line.split(',').map((s) => s.trim().replace(/^"|"$/g, ''));
        if (!csvTitle || !csvAmount) return null;
        return { title: csvTitle, amount: csvAmount, type: csvType || 'EXPENSE', currency: defaultCurrency };
      })
      .filter(Boolean);
    if (rows.length > 0) {
      await apiFetch('/api/v1/transactions/import', { method: 'POST', body: JSON.stringify(rows) });
      qc.invalidateQueries({ queryKey: ['transactions'] });
      qc.invalidateQueries({ queryKey: ['insights-summary'] });
    }
    e.target.value = '';
  };

  const handleAttachReceipt = async (txId: string, e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (!file) return;
    await apiFetch(`/api/v1/transactions/${txId}/attachments`, {
      method: 'POST',
      body: JSON.stringify({
        fileName: file.name,
        contentType: file.type || 'application/octet-stream',
        sizeBytes: file.size,
      }),
    });
    e.target.value = '';
  };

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
        <div className="flex items-center gap-2">
          <label className="min-h-[44px] px-3 rounded-lg border border-[#BFC8CC] dark:border-[#2D363E] text-xs font-medium flex items-center gap-1.5 cursor-pointer">
            <Upload className="w-3.5 h-3.5" />
            Import CSV
            <input type="file" accept=".csv" onChange={handleCsvImport} className="hidden" />
          </label>
          <button
            onClick={() => setShowDeleted((v) => !v)}
            className="min-h-[44px] px-3 rounded-lg border border-[#BFC8CC] dark:border-[#2D363E] text-xs font-medium"
          >
            {showDeleted ? 'Show Active' : 'Deleted Trash'}
          </button>
          <button
            onClick={() => setShowAddModal(true)}
            className="min-h-[44px] px-4 rounded-lg bg-[#004352] dark:bg-[#90D0E5] text-white dark:text-[#003642] text-sm font-medium"
          >
            + Add transaction
          </button>
        </div>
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
            <div key={tx.id} className="p-4 flex flex-col sm:flex-row sm:items-center sm:justify-between gap-3">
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
                  {tx.type === 'INCOME' ? '+' : '−'}{currencySymbol(tx.currency)}{tx.amount} {tx.currency}
                </span>
                {(activeWorkspaceId || tx.visibility === 'SHARED') && (
                  <button
                    onClick={() => toggleShareMutation.mutate(tx)}
                    className="min-h-[44px] px-2.5 rounded-lg text-xs bg-[#ECF4FF] dark:bg-[#182029]"
                  >
                    {tx.visibility === 'SHARED' ? 'Make Private' : 'Share'}
                  </button>
                )}
                {showDeleted ? (
                  <button
                    onClick={() => restoreMutation.mutate(tx.id)}
                    aria-label="Restore transaction"
                    className="min-h-[44px] px-3 flex items-center gap-1 rounded-lg bg-[#D2F4E0] text-[#0B3B24] text-xs font-medium"
                  >
                    <RotateCcw className="w-3.5 h-3.5" /> Restore
                  </button>
                ) : (
                  <>
                    <label
                      aria-label="Attach receipt"
                      className="min-h-[44px] min-w-[44px] flex items-center justify-center rounded-lg hover:bg-[#ECF4FF] dark:hover:bg-[#182029] cursor-pointer"
                    >
                      <Paperclip className="w-4 h-4" />
                      <input type="file" onChange={(e) => handleAttachReceipt(tx.id, e)} className="hidden" />
                    </label>
                    <button
                      onClick={() => setEditingTx(tx)}
                      aria-label="Edit transaction"
                      className="min-h-[44px] min-w-[44px] flex items-center justify-center rounded-lg hover:bg-[#ECF4FF] dark:hover:bg-[#182029]"
                    >
                      <Pencil className="w-4 h-4" />
                    </button>
                    <button
                      onClick={() => deleteMutation.mutate(tx.id)}
                      aria-label="Delete transaction"
                      className="min-h-[44px] min-w-[44px] flex items-center justify-center rounded-lg hover:bg-[#FFDAD5] hover:text-[#930009]"
                    >
                      <Trash2 className="w-4 h-4" />
                    </button>
                  </>
                )}
              </div>
            </div>
          ))
        ) : (
          <div className="p-8 text-center text-sm opacity-70">No transactions yet. Add your first one!</div>
        )}
      </div>

      <div className="p-4 rounded-[10px] bg-white dark:bg-[#141C25] border border-[#BFC8CC]/40 dark:border-[#2D363E] space-y-3">
        <h2 className="text-sm font-semibold">Recurring Rules</h2>
        <form
          onSubmit={(e) => {
            e.preventDefault();
            createRecurringMutation.mutate();
          }}
          className="flex flex-col sm:flex-row gap-2"
        >
          <input
            required
            placeholder="Monthly bill (e.g. Internet)"
            value={recTitle}
            onChange={(e) => setRecTitle(e.target.value)}
            className="flex-1 min-h-[44px] px-3 rounded-lg border border-[#BFC8CC] dark:border-[#2D363E] bg-transparent text-xs"
          />
          <input
            required
            type="number"
            step="0.01"
            placeholder="Amount"
            value={recAmount}
            onChange={(e) => setRecAmount(e.target.value)}
            className="w-full sm:w-32 min-h-[44px] px-3 rounded-lg border border-[#BFC8CC] dark:border-[#2D363E] bg-transparent font-mono tabular-nums text-xs"
          />
          <button
            type="submit"
            className="min-h-[44px] px-3 rounded-lg bg-[#004352] dark:bg-[#90D0E5] text-white dark:text-[#003642] text-xs font-medium"
          >
            Add rule
          </button>
        </form>
        {recurring && recurring.length > 0 && (
          <div className="divide-y divide-[#BFC8CC]/30 dark:divide-[#2D363E]">
            {recurring.map((r) => (
              <div key={r.id} className="py-2 text-xs flex items-center justify-between gap-2">
                <span>{r.title} ({r.frequency})</span>
                <div className="flex items-center gap-3">
                  <span className="font-mono tabular-nums">${r.amount} · Next {r.nextRunAt}</span>
                  <button
                    onClick={() => deleteRecurringMutation.mutate(r.id)}
                    className="text-[#BA1A1A] hover:underline"
                  >
                    Remove
                  </button>
                </div>
              </div>
            ))}
          </div>
        )}
      </div>

      {editingTx && (
        <div className="fixed inset-0 z-50 bg-black/40 flex items-end sm:items-center justify-center p-0 sm:p-4">
          <form
            onSubmit={(e) => {
              e.preventDefault();
              editMutation.mutate(editingTx);
            }}
            className="w-full sm:max-w-md rounded-t-2xl sm:rounded-[10px] bg-white dark:bg-[#141C25] p-6 space-y-4"
          >
            <h2 className="text-lg font-semibold">Edit Transaction</h2>
            <input
              type="text"
              required
              value={editingTx.title}
              onChange={(e) => setEditingTx({ ...editingTx, title: e.target.value })}
              className="w-full min-h-[44px] px-3 rounded-lg border border-[#BFC8CC] dark:border-[#2D363E] bg-transparent text-sm"
            />
            <input
              type="number"
              step="0.01"
              required
              value={editingTx.amount}
              onChange={(e) => setEditingTx({ ...editingTx, amount: e.target.value })}
              className="w-full min-h-[44px] px-3 rounded-lg border border-[#BFC8CC] dark:border-[#2D363E] bg-transparent font-mono tabular-nums text-sm"
            />
            <div className="flex gap-2">
              <button
                type="button"
                onClick={() => setEditingTx(null)}
                className="flex-1 min-h-[44px] rounded-lg border border-[#BFC8CC] dark:border-[#2D363E] text-sm"
              >
                Cancel
              </button>
              <button
                type="submit"
                className="flex-1 min-h-[44px] rounded-lg bg-[#004352] dark:bg-[#90D0E5] text-white dark:text-[#003642] text-sm font-medium"
              >
                Save changes
              </button>
            </div>
          </form>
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
