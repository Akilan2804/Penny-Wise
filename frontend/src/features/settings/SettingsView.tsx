import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { apiFetch } from '../../lib/api';
import { useAuth } from '../auth/AuthContext';

interface SessionItem {
  id: string;
  deviceLabel: string;
  platform: string;
  lastUsedAt: string;
}

export function SettingsView() {
  const { user, logout, refreshProfile } = useAuth();
  const qc = useQueryClient();

  const { data: sessions } = useQuery({
    queryKey: ['sessions'],
    queryFn: () => apiFetch<SessionItem[]>('/api/v1/me/sessions'),
  });

  const toggleAiMutation = useMutation({
    mutationFn: (enabled: boolean) =>
      apiFetch('/api/v1/me', {
        method: 'PATCH',
        body: JSON.stringify({ aiConsentEnabled: enabled }),
      }),
    onSuccess: () => refreshProfile(),
  });

  const updatePrefsMutation = useMutation({
    mutationFn: (patch: { defaultCurrency?: string; notifyEmail?: boolean; notifyPush?: boolean }) =>
      apiFetch('/api/v1/me', {
        method: 'PATCH',
        body: JSON.stringify(patch),
      }),
    onSuccess: async () => {
      await refreshProfile();
      qc.invalidateQueries({ queryKey: ['insights-summary'] });
      qc.invalidateQueries({ queryKey: ['insights-categories'] });
      qc.invalidateQueries({ queryKey: ['transactions'] });
      qc.invalidateQueries({ queryKey: ['budgets'] });
      qc.invalidateQueries({ queryKey: ['goals'] });
    },
  });

  const revokeMutation = useMutation({
    mutationFn: (id: string) => apiFetch(`/api/v1/me/sessions/${id}`, { method: 'DELETE' }),
    onSuccess: () => qc.invalidateQueries({ queryKey: ['sessions'] }),
  });

  const deleteAccountMutation = useMutation({
    mutationFn: () => apiFetch('/api/v1/me', { method: 'DELETE' }),
    onSuccess: () => logout(),
  });

  return (
    <div className="space-y-6">
      <h1 className="text-2xl font-semibold tracking-tight">Settings &amp; Privacy</h1>

      <div className="p-5 rounded-[10px] bg-white dark:bg-[#141C25] border border-[#BFC8CC]/40 dark:border-[#2D363E] space-y-3">
        <h2 className="font-semibold">Account &amp; Preferences</h2>
        <p className="text-sm">{user?.fullName} ({user?.email})</p>
        <div className="flex items-center justify-between pt-2">
          <span className="text-sm">Default Currency</span>
          <select
            value={user?.defaultCurrency ?? 'USD'}
            onChange={(e) => updatePrefsMutation.mutate({ defaultCurrency: e.target.value })}
            className="min-h-[44px] px-3 rounded-lg bg-[#ECF4FF] dark:bg-[#182029] text-xs font-medium"
          >
            {['USD', 'EUR', 'GBP', 'INR', 'CAD'].map((c) => (
              <option key={c} value={c}>{c}</option>
            ))}
          </select>
        </div>
        <div className="flex items-center justify-between">
          <span className="text-sm">Email Notifications</span>
          <button
            onClick={() => updatePrefsMutation.mutate({ notifyEmail: !(user?.notifyEmail ?? true) })}
            className="min-h-[44px] px-3 rounded-lg bg-[#ECF4FF] dark:bg-[#182029] text-xs font-medium"
          >
            {(user?.notifyEmail ?? true) ? 'On' : 'Off'}
          </button>
        </div>
        <div className="flex items-center justify-between">
          <span className="text-sm">Mobile Push Notifications</span>
          <button
            onClick={() => updatePrefsMutation.mutate({ notifyPush: !(user?.notifyPush ?? true) })}
            className="min-h-[44px] px-3 rounded-lg bg-[#ECF4FF] dark:bg-[#182029] text-xs font-medium"
          >
            {(user?.notifyPush ?? true) ? 'On' : 'Off'}
          </button>
        </div>
        <div className="flex items-center justify-between">
          <span className="text-sm">AI Finance Assistant Consent</span>
          <button
            onClick={() => toggleAiMutation.mutate(!user?.aiConsentEnabled)}
            className="min-h-[44px] px-3 rounded-lg bg-[#ECF4FF] dark:bg-[#182029] text-xs font-medium"
          >
            {user?.aiConsentEnabled ? 'Enabled (Click to disable)' : 'Disabled (Click to enable)'}
          </button>
        </div>
        <div className="flex flex-wrap gap-2">
          <button
            onClick={logout}
            className="min-h-[44px] px-4 rounded-lg bg-[#ECF4FF] dark:bg-[#182029] text-sm font-medium"
          >
            Sign out
          </button>
          <button
            onClick={() => {
              if (window.confirm('Delete your PennyWise account? This revokes all sessions and removes your profile.')) {
                deleteAccountMutation.mutate();
              }
            }}
            className="min-h-[44px] px-4 rounded-lg bg-[#FFDAD5] text-[#930009] text-sm font-medium"
          >
            Delete account
          </button>
        </div>
      </div>

      <div className="p-5 rounded-[10px] bg-white dark:bg-[#141C25] border border-[#BFC8CC]/40 dark:border-[#2D363E] space-y-3">
        <h2 className="font-semibold">Active Sessions</h2>
        <div className="divide-y divide-[#BFC8CC]/30 dark:divide-[#2D363E]">
          {sessions?.map((s) => (
            <div key={s.id} className="py-2.5 flex items-center justify-between text-sm">
              <div>
                <p className="font-medium">{s.deviceLabel}</p>
                <p className="text-xs opacity-70">
                  {s.platform} · Last active {new Date(s.lastUsedAt).toLocaleString()}
                </p>
              </div>
              <button
                onClick={() => revokeMutation.mutate(s.id)}
                className="min-h-[44px] px-3 rounded-lg text-xs text-[#BA1A1A] hover:bg-[#FFDAD5]"
              >
                Revoke
              </button>
            </div>
          ))}
        </div>
      </div>
    </div>
  );
}
