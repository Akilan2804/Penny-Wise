import { useQuery } from '@tanstack/react-query';
import { apiFetch } from '../../lib/api';
import { currencySymbol, exportCsvFile } from '../../lib/platform';
import { useAuth } from '../auth/AuthContext';
import { Download, Lock, Users, ArrowUpRight, ArrowDownRight } from 'lucide-react';

interface SummaryResponse {
  totalIncome: string;
  totalExpense: string;
  netCashflow: string;
  sharedExpense: string;
  transactionCount: number;
  currency: string;
}

export function DashboardView({ onOpenAdd }: { onOpenAdd: () => void }) {
  const { user } = useAuth();
  const { data, isLoading } = useQuery({
    queryKey: ['insights-summary'],
    queryFn: () => apiFetch<SummaryResponse>('/api/v1/insights/summary'),
  });
  const activeCurrency = data?.currency || user?.defaultCurrency || 'USD';
  const sym = currencySymbol(activeCurrency);

  const { data: trends } = useQuery({
    queryKey: ['insights-trends'],
    queryFn: () =>
      apiFetch<{ month: string; income: string; expense: string; net: string }[]>('/api/v1/insights/trends'),
  });

  const { data: categories } = useQuery({
    queryKey: ['insights-categories'],
    queryFn: () =>
      apiFetch<{ category: string; amount: string; amountMinor: number }[]>('/api/v1/insights/categories'),
  });

  const maxCategoryMinor = Math.max(1, ...(categories?.map((c) => c.amountMinor) ?? [1]));

  const handleExport = async () => {
    const csv = await apiFetch<string>('/api/v1/transactions/export');
    await exportCsvFile('pennywise-transactions.csv', csv);
  };

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div>
          <h1 className="text-2xl font-semibold tracking-tight">Monthly Overview</h1>
          <p className="text-sm text-[#40484B] dark:text-[#BFC8CC]">
            Clear Horizon · Private by default
          </p>
        </div>
        <div className="flex items-center gap-2">
          <button
            onClick={handleExport}
            className="min-h-[44px] px-4 rounded-lg border border-[#BFC8CC] dark:border-[#2D363E] text-sm font-medium flex items-center gap-2 hover:bg-[#ECF4FF] dark:hover:bg-[#182029]"
          >
            <Download className="w-4 h-4" />
            Export CSV
          </button>
          <button
            onClick={onOpenAdd}
            className="min-h-[44px] px-4 rounded-lg bg-[#004352] dark:bg-[#90D0E5] text-white dark:text-[#003642] text-sm font-medium"
          >
            + Add transaction
          </button>
        </div>
      </div>

      {isLoading ? (
        <div className="p-8 text-center text-sm opacity-70">Loading summary...</div>
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
          <div className="p-5 rounded-[10px] bg-white dark:bg-[#141C25] border border-[#BFC8CC]/40 dark:border-[#2D363E]">
            <div className="flex items-center justify-between text-xs font-medium text-[#40484B] dark:text-[#BFC8CC]">
              <span>NET CASHFLOW</span>
              <span className="inline-flex items-center gap-1 px-2 py-0.5 rounded-[6px] bg-[#ECF4FF] dark:bg-[#182029] text-[#004352] dark:text-[#90D0E5]">
                <Lock className="w-3 h-3" /> Private
              </span>
            </div>
            <p className="mt-3 text-2xl font-mono tabular-nums font-semibold">
              {sym}{data?.netCashflow ?? '0.00'} {activeCurrency}
            </p>
            <p className="mt-1 text-xs text-[#1B6B46] dark:text-[#D2F4E0] inline-flex items-center gap-1">
              <ArrowUpRight className="w-3.5 h-3.5" /> Income: {sym}{data?.totalIncome ?? '0.00'}
            </p>
          </div>

          <div className="p-5 rounded-[10px] bg-white dark:bg-[#141C25] border border-[#BFC8CC]/40 dark:border-[#2D363E]">
            <div className="flex items-center justify-between text-xs font-medium text-[#40484B] dark:text-[#BFC8CC]">
              <span>TOTAL EXPENSES</span>
              <span className="inline-flex items-center gap-1 px-2 py-0.5 rounded-[6px] bg-[#ECF4FF] dark:bg-[#182029] text-[#004352] dark:text-[#90D0E5]">
                <Lock className="w-3 h-3" /> Private
              </span>
            </div>
            <p className="mt-3 text-2xl font-mono tabular-nums font-semibold">
              −{sym}{data?.totalExpense ?? '0.00'} {activeCurrency}
            </p>
            <p className="mt-1 text-xs text-[#40484B] dark:text-[#BFC8CC] inline-flex items-center gap-1">
              <ArrowDownRight className="w-3.5 h-3.5" /> {data?.transactionCount ?? 0} authorized records
            </p>
          </div>

          <div className="p-5 rounded-[10px] bg-white dark:bg-[#141C25] border border-[#BFC8CC]/40 dark:border-[#2D363E]">
            <div className="flex items-center justify-between text-xs font-medium text-[#40484B] dark:text-[#BFC8CC]">
              <span>SHARED HOUSEHOLD</span>
              <span className="inline-flex items-center gap-1 px-2 py-0.5 rounded-[6px] bg-[#FEB95F]/30 text-[#744900] dark:text-[#FEB95F]">
                <Users className="w-3 h-3" /> Shared
              </span>
            </div>
            <p className="mt-3 text-2xl font-mono tabular-nums font-semibold">
              {sym}{data?.sharedExpense ?? '0.00'} {activeCurrency}
            </p>
            <p className="mt-1 text-xs text-[#40484B] dark:text-[#BFC8CC]">
              Explicitly shared expenses
            </p>
          </div>
        </div>
      )}

      {categories && categories.length > 0 && (
        <div className="p-5 rounded-[10px] bg-white dark:bg-[#141C25] border border-[#BFC8CC]/40 dark:border-[#2D363E] space-y-3">
          <h2 className="text-sm font-semibold">Spending by Category</h2>
          <div className="space-y-2.5">
            {categories.map((c) => (
              <div key={c.category} className="space-y-1">
                <div className="flex justify-between text-xs">
                  <span className="font-medium">{c.category}</span>
                  <span className="font-mono tabular-nums">{sym}{c.amount}</span>
                </div>
                <div className="h-2 rounded-full bg-[#E6EFFA] dark:bg-[#222B33] overflow-hidden">
                  <div
                    className="h-full bg-[#004352] dark:bg-[#90D0E5]"
                    style={{ width: `${Math.round((c.amountMinor * 100) / maxCategoryMinor)}%` }}
                  />
                </div>
              </div>
            ))}
          </div>
        </div>
      )}

      {trends && trends.length > 0 && (
        <div className="p-5 rounded-[10px] bg-white dark:bg-[#141C25] border border-[#BFC8CC]/40 dark:border-[#2D363E] space-y-3">
          <h2 className="text-sm font-semibold">Monthly Trends</h2>
          <div className="divide-y divide-[#BFC8CC]/30 dark:divide-[#2D363E]">
            {trends.map((t) => (
              <div key={t.month} className="py-2 flex items-center justify-between text-xs font-mono tabular-nums">
                <span className="font-sans font-medium">{t.month}</span>
                <span>+{t.income} / −{t.expense} (Net {t.net})</span>
              </div>
            ))}
          </div>
        </div>
      )}
    </div>
  );
}
