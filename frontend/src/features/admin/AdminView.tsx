import { useQuery } from '@tanstack/react-query';
import { apiFetch } from '../../lib/api';
import { ShieldAlert } from 'lucide-react';

export function AdminView() {
  const { data: overview } = useQuery({
    queryKey: ['admin-overview'],
    queryFn: () => apiFetch<{ totalUsers: number; totalWorkspaces: number }>('/api/v1/admin/overview'),
  });

  const { data: audit } = useQuery({
    queryKey: ['admin-audit'],
    queryFn: () =>
      apiFetch<{ id: string; actorUserId: string; entityType: string; action: string; details: string; createdAt: string }[]>(
        '/api/v1/admin/audit'
      ),
  });

  return (
    <div className="space-y-6">
      <div className="flex items-center gap-2">
        <ShieldAlert className="w-5 h-5 text-[#004352] dark:text-[#90D0E5]" />
        <h1 className="text-2xl font-semibold tracking-tight">Platform Admin Console</h1>
      </div>

      <p className="text-xs text-[#40484B] dark:text-[#BFC8CC]">
        Strict privacy boundary: private transactions, budgets, and goals are never accessible here.
      </p>

      <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
        <div className="p-5 rounded-[10px] bg-white dark:bg-[#141C25] border border-[#BFC8CC]/40 dark:border-[#2D363E]">
          <p className="text-xs font-medium opacity-70">TOTAL USERS</p>
          <p className="mt-2 text-2xl font-mono tabular-nums font-semibold">{overview?.totalUsers ?? 0}</p>
        </div>
        <div className="p-5 rounded-[10px] bg-white dark:bg-[#141C25] border border-[#BFC8CC]/40 dark:border-[#2D363E]">
          <p className="text-xs font-medium opacity-70">TOTAL WORKSPACES</p>
          <p className="mt-2 text-2xl font-mono tabular-nums font-semibold">{overview?.totalWorkspaces ?? 0}</p>
        </div>
      </div>

      <div className="p-5 rounded-[10px] bg-white dark:bg-[#141C25] border border-[#BFC8CC]/40 dark:border-[#2D363E] space-y-3">
        <h2 className="font-semibold text-sm">Recent Platform Audit Events</h2>
        <div className="divide-y divide-[#BFC8CC]/30 dark:divide-[#2D363E]">
          {audit?.length ? (
            audit.map((a) => (
              <div key={a.id} className="py-2 text-xs flex items-center justify-between gap-2">
                <span>{a.action} · {a.entityType} — {a.details}</span>
                <span className="opacity-60">{new Date(a.createdAt).toLocaleString()}</span>
              </div>
            ))
          ) : (
            <p className="text-xs opacity-60">No audit events recorded.</p>
          )}
        </div>
      </div>
    </div>
  );
}
