import { useEffect, useState } from 'react';
import { useAuth } from './AuthContext';
import { apiFetch } from '../../lib/api';
import { Lock } from 'lucide-react';

export function AuthScreen({
  initialMode = 'login',
  onBack,
}: {
  initialMode?: 'login' | 'register';
  onBack?: () => void;
}) {
  const { login, register } = useAuth();
  const [mode, setMode] = useState<'login' | 'register' | 'forgot'>(initialMode);
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [fullName, setFullName] = useState('');
  const [error, setError] = useState<string | null>(null);
  const [info, setInfo] = useState<string | null>(null);
  const [loading, setLoading] = useState(false);

  // Pre-warm backend as soon as the sign-in page opens
  useEffect(() => {
    const base = import.meta.env.VITE_API_BASE_URL ?? 'http://localhost:8080';
    fetch(`${base}/actuator/health`).catch(() => {});
  }, []);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError(null);
    setInfo(null);
    setLoading(true);
    try {
      if (mode === 'login') {
        await login(email, password);
      } else if (mode === 'register') {
        await register(email, password, fullName);
      } else {
        await apiFetch('/api/v1/auth/forgot-password', {
          method: 'POST',
          body: JSON.stringify({ email }),
        });
        setInfo('If that email exists, a password reset link has been sent.');
      }
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Authentication failed');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="min-h-screen flex items-center justify-center bg-[#F7F9FF] dark:bg-[#0B141C] p-4">
      <div className="w-full max-w-md rounded-[10px] bg-white dark:bg-[#141C25] border border-[#BFC8CC]/40 dark:border-[#2D363E] p-6 sm:p-8 space-y-6 shadow-sm">
        <div className="flex items-center justify-between gap-3">
          <div className="flex items-center gap-3">
            <div className="w-12 h-12 rounded-full overflow-hidden ring-1 ring-[#855400]/40 shadow-xs shrink-0 bg-[#FAF6EE]">
              <img
                src="/logo.jpg"
                alt="PennyWise"
                className="w-full h-full object-cover scale-125"
              />
            </div>
            <div>
              <h1 className="text-xl font-semibold">PennyWise</h1>
              <p className="text-xs text-[#40484B] dark:text-[#BFC8CC]">
                Personal &amp; family finance, private by default
              </p>
            </div>
          </div>
          {onBack && (
            <button
              type="button"
              onClick={onBack}
              className="text-xs font-medium text-[#004352] dark:text-[#90D0E5] hover:underline"
            >
              Back
            </button>
          )}
        </div>

        <div className="flex rounded-lg bg-[#ECF4FF] dark:bg-[#182029] p-1">
          <button
            type="button"
            onClick={() => setMode('login')}
            className={`flex-1 min-h-[44px] rounded-md text-sm font-medium transition ${
              mode === 'login' ? 'bg-white dark:bg-[#222B33] shadow-xs' : 'opacity-70'
            }`}
          >
            Sign in
          </button>
          <button
            type="button"
            onClick={() => setMode('register')}
            className={`flex-1 min-h-[44px] rounded-md text-sm font-medium transition ${
              mode === 'register' ? 'bg-white dark:bg-[#222B33] shadow-xs' : 'opacity-70'
            }`}
          >
            Create account
          </button>
        </div>

        {error && (
          <div className="p-3 rounded-lg bg-[#FFDAD5] text-[#930009] text-sm">
            {error}
          </div>
        )}

        {info && (
          <div className="p-3 rounded-lg bg-[#D2F4E0] text-[#0B3B24] text-sm">
            {info}
          </div>
        )}

        <form onSubmit={handleSubmit} className="space-y-4">
          {mode === 'register' && (
            <div>
              <label className="block text-xs font-medium mb-1">Full name</label>
              <input
                type="text"
                required
                value={fullName}
                onChange={(e) => setFullName(e.target.value)}
                placeholder="Alice Miller"
                className="w-full min-h-[44px] px-3 rounded-lg border border-[#BFC8CC] dark:border-[#2D363E] bg-transparent text-sm"
              />
            </div>
          )}

          <div>
            <label className="block text-xs font-medium mb-1">Email</label>
            <input
              type="email"
              required
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              placeholder="alice@example.com"
              className="w-full min-h-[44px] px-3 rounded-lg border border-[#BFC8CC] dark:border-[#2D363E] bg-transparent text-sm"
            />
          </div>

          {mode !== 'forgot' && (
            <div>
              <label className="block text-xs font-medium mb-1">
                Password {mode === 'register' && <span className="opacity-60">(min 10 chars)</span>}
              </label>
              <input
                type="password"
                required
                minLength={mode === 'register' ? 10 : 1}
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                placeholder="••••••••••••"
                className="w-full min-h-[44px] px-3 rounded-lg border border-[#BFC8CC] dark:border-[#2D363E] bg-transparent text-sm"
              />
            </div>
          )}

          <button
            type="submit"
            disabled={loading}
            className="w-full min-h-[44px] rounded-lg bg-[#004352] dark:bg-[#90D0E5] text-white dark:text-[#003642] font-medium text-sm hover:opacity-95 disabled:opacity-50"
          >
            {loading ? 'Please wait...' : mode === 'login' ? 'Sign in' : mode === 'register' ? 'Create account' : 'Send reset link'}
          </button>

          {mode === 'login' && (
            <button
              type="button"
              onClick={() => setMode('forgot')}
              className="w-full text-xs text-[#004352] dark:text-[#90D0E5] hover:underline"
            >
              Forgot password?
            </button>
          )}
        </form>

        <div className="flex items-center gap-2 text-xs text-[#40484B] dark:text-[#BFC8CC]">
          <Lock className="w-3.5 h-3.5 text-[#004352] dark:text-[#90D0E5]" />
          <span>Your personal records stay private unless you explicitly share them.</span>
        </div>
      </div>
    </div>
  );
}
