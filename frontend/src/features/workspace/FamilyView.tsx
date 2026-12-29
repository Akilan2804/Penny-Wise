import { useState } from 'react';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { apiFetch } from '../../lib/api';
import { useAuth } from '../auth/AuthContext';
import { Users, UserPlus } from 'lucide-react';

export interface WorkspaceItem {
  id: string;
  name: string;
  defaultCurrency: string;
}

export function FamilyView({
  onSelectWorkspace,
}: {
  onSelectWorkspace: (ws: WorkspaceItem) => void;
}) {
  const qc = useQueryClient();
  const { user } = useAuth();
  const defaultCurrency = user?.defaultCurrency || 'USD';
  const [name, setName] = useState('');
  const [inviteEmail, setInviteEmail] = useState('');
  const [selectedId, setSelectedId] = useState<string | null>(null);

  const { data: workspaces } = useQuery({
    queryKey: ['workspaces'],
    queryFn: () => apiFetch<WorkspaceItem[]>('/api/v1/workspaces'),
  });

  const { data: pendingInvites } = useQuery({
    queryKey: ['pending-invites'],
    queryFn: () =>
      apiFetch<{ id: string; workspaceId: string; role: string }[]>('/api/v1/workspaces/invitations/pending'),
  });

  const acceptInviteMutation = useMutation({
    mutationFn: (id: string) =>
      apiFetch(`/api/v1/workspaces/invitations/${id}/accept`, { method: 'POST' }),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ['pending-invites'] });
      qc.invalidateQueries({ queryKey: ['workspaces'] });
    },
  });

  const { data: members } = useQuery({
    queryKey: ['workspace-members', selectedId],
    enabled: Boolean(selectedId),
    queryFn: () =>
      apiFetch<{ id: string; fullName: string; email: string; role: string }[]>(
        `/api/v1/workspaces/${selectedId}/members`
      ),
  });

  const { data: audit } = useQuery({
    queryKey: ['workspace-audit', selectedId],
    enabled: Boolean(selectedId),
    queryFn: () =>
      apiFetch<{ id: string; action: string; entityType: string; details: string; createdAt: string }[]>(
        `/api/v1/workspaces/${selectedId}/audit`
      ),
  });

  const createMutation = useMutation({
    mutationFn: () =>
      apiFetch<WorkspaceItem>('/api/v1/workspaces', {
        method: 'POST',
        body: JSON.stringify({ name, defaultCurrency }),
      }),
    onSuccess: (ws) => {
      setName('');
      setSelectedId(ws.id);
      onSelectWorkspace(ws);
      qc.invalidateQueries({ queryKey: ['workspaces'] });
    },
  });

  const inviteMutation = useMutation({
    mutationFn: () =>
      apiFetch(`/api/v1/workspaces/${selectedId}/invitations`, {
        method: 'POST',
        body: JSON.stringify({ email: inviteEmail, role: 'CONTRIBUTOR' }),
      }),
    onSuccess: () => setInviteEmail(''),
  });

  return (
    <div className="space-y-6">
      <h1 className="text-2xl font-semibold tracking-tight">Family Workspaces</h1>

      {pendingInvites && pendingInvites.length > 0 && (
        <div className="p-4 rounded-[10px] bg-[#FEB95F]/20 border border-[#855400]/30 space-y-2">
          <p className="text-sm font-semibold">Pending Workspace Invitations</p>
          {pendingInvites.map((inv) => (
            <div key={inv.id} className="flex items-center justify-between text-sm">
              <span>Role: {inv.role}</span>
              <button
                onClick={() => acceptInviteMutation.mutate(inv.id)}
                className="min-h-[44px] px-3 rounded-lg bg-[#004352] text-white text-xs font-medium"
              >
                Accept
              </button>
            </div>
          ))}
        </div>
      )}

      <form
        onSubmit={(e) => {
          e.preventDefault();
          createMutation.mutate();
        }}
        className="p-4 rounded-[10px] bg-white dark:bg-[#141C25] border border-[#BFC8CC]/40 dark:border-[#2D363E] flex flex-col sm:flex-row gap-3"
      >
        <input
          required
          placeholder="Household name (e.g. Miller Household)"
          value={name}
          onChange={(e) => setName(e.target.value)}
          className="flex-1 min-h-[44px] px-3 rounded-lg border border-[#BFC8CC] dark:border-[#2D363E] bg-transparent text-sm"
        />
        <button
          type="submit"
          disabled={createMutation.isPending}
          className="min-h-[44px] px-4 rounded-lg bg-[#004352] dark:bg-[#90D0E5] text-white dark:text-[#003642] text-sm font-medium disabled:opacity-50"
        >
          {createMutation.isPending ? 'Creating...' : 'Create workspace'}
        </button>
      </form>

      {createMutation.isError && (
        <div className="p-3 rounded-lg bg-[#FFDAD5] text-[#930009] text-sm">
          {createMutation.error instanceof Error ? createMutation.error.message : 'Could not create workspace'}
        </div>
      )}

      <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
        {workspaces?.map((ws) => (
          <div
            key={ws.id}
            onClick={() => {
              setSelectedId(ws.id);
              onSelectWorkspace(ws);
            }}
            className="cursor-pointer p-5 rounded-[10px] bg-white dark:bg-[#141C25] border border-[#BFC8CC]/40 dark:border-[#2D363E] space-y-2 hover:border-[#004352]"
          >
            <div className="flex items-center gap-2 font-semibold">
              <Users className="w-4 h-4 text-[#855400] dark:text-[#FEB95F]" />
              {ws.name}
            </div>
            <p className="text-xs text-[#40484B] dark:text-[#BFC8CC]">
              Currency: {ws.defaultCurrency} · Click to view members &amp; switch scope
            </p>
          </div>
        ))}
      </div>

      {selectedId && (
        <div className="p-5 rounded-[10px] bg-white dark:bg-[#141C25] border border-[#BFC8CC]/40 dark:border-[#2D363E] space-y-4">
          <h2 className="font-semibold">Members &amp; Invitations</h2>
          <form
            onSubmit={(e) => {
              e.preventDefault();
              inviteMutation.mutate();
            }}
            className="flex flex-col sm:flex-row gap-2"
          >
            <input
              type="email"
              required
              placeholder="Invite family member by email"
              value={inviteEmail}
              onChange={(e) => setInviteEmail(e.target.value)}
              className="flex-1 min-h-[44px] px-3 rounded-lg border border-[#BFC8CC] dark:border-[#2D363E] bg-transparent text-sm"
            />
            <button
              type="submit"
              className="min-h-[44px] px-4 rounded-lg bg-[#004352] dark:bg-[#90D0E5] text-white dark:text-[#003642] text-sm font-medium flex items-center gap-2"
            >
              <UserPlus className="w-4 h-4" /> Invite
            </button>
          </form>

          <div className="divide-y divide-[#BFC8CC]/30 dark:divide-[#2D363E]">
            {members?.map((m) => (
              <div key={m.id} className="py-2.5 flex items-center justify-between text-sm">
                <div>
                  <p className="font-medium">{m.fullName}</p>
                  <p className="text-xs opacity-70">{m.email}</p>
                </div>
                <span className="px-2 py-0.5 rounded bg-[#ECF4FF] dark:bg-[#182029] text-xs font-medium">
                  {m.role}
                </span>
              </div>
            ))}
          </div>

          <div className="pt-4 border-t border-[#BFC8CC]/30 dark:border-[#2D363E] space-y-2">
            <h3 className="text-sm font-semibold">Workspace Activity Audit Trail</h3>
            {audit?.length ? (
              audit.map((a) => (
                <div key={a.id} className="text-xs flex items-center justify-between py-1">
                  <span>{a.action} · {a.entityType} — {a.details}</span>
                  <span className="opacity-60">{new Date(a.createdAt).toLocaleString()}</span>
                </div>
              ))
            ) : (
              <p className="text-xs opacity-60">No audit events recorded yet.</p>
            )}
          </div>
        </div>
      )}
    </div>
  );
}
