import { useState } from 'react';
import { useMutation } from '@tanstack/react-query';
import { apiFetch } from '../../lib/api';
import { useAuth } from '../auth/AuthContext';
import { Sparkles, ShieldCheck } from 'lucide-react';

interface AiReply {
  reply: string;
  sourcePeriod: string;
  scope: string;
  recordCount: number;
  suggestionOnly: boolean;
}

export function AiAssistantView() {
  const { user, refreshProfile } = useAuth();
  const [prompt, setPrompt] = useState('');
  const [includeWorkspace, setIncludeWorkspace] = useState(false);
  const [history, setHistory] = useState<{ q: string; a: AiReply }[]>([]);

  const enableConsentMutation = useMutation({
    mutationFn: () =>
      apiFetch('/api/v1/me', {
        method: 'PATCH',
        body: JSON.stringify({ aiConsentEnabled: true }),
      }),
    onSuccess: () => refreshProfile(),
  });

  const askMutation = useMutation({
    mutationFn: (q: string) =>
      apiFetch<AiReply>('/api/v1/ai/messages', {
        method: 'POST',
        body: JSON.stringify({ prompt: q, includeWorkspaceContext: includeWorkspace }),
      }),
    onSuccess: (a, q) => {
      setHistory((prev) => [...prev, { q, a }]);
      setPrompt('');
    },
  });

  if (!user?.aiConsentEnabled) {
    return (
      <div className="max-w-lg mx-auto p-6 rounded-[10px] bg-white dark:bg-[#141C25] border border-[#BFC8CC]/40 dark:border-[#2D363E] space-y-4">
        <div className="flex items-center gap-2 text-[#2F3B65] dark:text-[#B8C5F7] font-semibold">
          <ShieldCheck className="w-5 h-5" />
          AI Finance Assistant — Opt-In Consent
        </div>
        <p className="text-sm text-[#40484B] dark:text-[#BFC8CC]">
          PennyWise AI only reads your authorized records, discloses the source period on every answer, and never makes changes without your explicit confirmation.
        </p>
        <button
          onClick={() => enableConsentMutation.mutate()}
          className="min-h-[44px] px-4 rounded-lg bg-[#2F3B65] dark:bg-[#B8C5F7] text-white dark:text-[#222E57] text-sm font-medium"
        >
          Enable AI Assistant
        </button>
      </div>
    );
  }

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-2">
        <h1 className="text-2xl font-semibold tracking-tight flex items-center gap-2">
          <Sparkles className="w-5 h-5 text-[#2F3B65] dark:text-[#B8C5F7]" />
          AI Finance Assistant
        </h1>
        <label className="flex items-center gap-2 text-xs">
          <input
            type="checkbox"
            checked={includeWorkspace}
            onChange={(e) => setIncludeWorkspace(e.target.checked)}
          />
          Include shared family workspace context
        </label>
      </div>

      <div className="space-y-3">
        {history.map((item, idx) => (
          <div key={idx} className="space-y-2">
            <div className="p-3 rounded-lg bg-[#ECF4FF] dark:bg-[#182029] text-sm font-medium">
              {item.q}
            </div>
            <div className="p-4 rounded-[10px] bg-white dark:bg-[#141C25] border border-[#BFC8CC]/40 dark:border-[#2D363E] space-y-2">
              <p className="text-sm">{item.a.reply}</p>
              <p className="text-xs text-[#40484B] dark:text-[#BFC8CC]">
                Source period: {item.a.sourcePeriod} · Scope: {item.a.scope} · Suggestions only
              </p>
            </div>
          </div>
        ))}
      </div>

      {askMutation.isError && (
        <div className="p-3 rounded-lg bg-[#FFDAD5] text-[#930009] text-sm">
          {askMutation.error instanceof Error ? askMutation.error.message : 'Could not get response'}
        </div>
      )}

      <form
        onSubmit={(e) => {
          e.preventDefault();
          if (prompt.trim()) askMutation.mutate(prompt.trim());
        }}
        className="flex gap-2"
      >
        <input
          value={prompt}
          onChange={(e) => setPrompt(e.target.value)}
          placeholder="Ask about your spending, budgets, or savings..."
          className="flex-1 min-h-[44px] px-3 rounded-lg bg-white dark:bg-[#141C25] border border-[#BFC8CC] dark:border-[#2D363E] text-sm"
        />
        <button
          type="submit"
          disabled={askMutation.isPending}
          className="min-h-[44px] px-4 rounded-lg bg-[#2F3B65] dark:bg-[#B8C5F7] text-white dark:text-[#222E57] text-sm font-medium"
        >
          Ask
        </button>
      </form>
    </div>
  );
}
