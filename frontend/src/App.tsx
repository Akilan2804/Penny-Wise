import { useState } from 'react';
import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import {
  Home,
  ArrowLeftRight,
  PieChart,
  Target,
  Users,
  Sparkles,
  Settings,
  Plus,
  Moon,
  Sun,
  Lock,
  ChevronDown,
  Bell,
  ShieldAlert,
} from 'lucide-react';
import { AdminView } from './features/admin/AdminView';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { apiFetch } from './lib/api';
import { AuthProvider, useAuth } from './features/auth/AuthContext';
import { AuthScreen } from './features/auth/AuthScreen';
import { LandingPage } from './features/auth/LandingPage';
import { DashboardView } from './features/dashboard/DashboardView';
import { TransactionsView } from './features/transactions/TransactionsView';
import { BudgetsView } from './features/budgets/BudgetsView';
import { GoalsView } from './features/goals/GoalsView';
import { FamilyView, type WorkspaceItem } from './features/workspace/FamilyView';
import { AiAssistantView } from './features/ai/AiAssistantView';
import { SettingsView } from './features/settings/SettingsView';

const queryClient = new QueryClient({
  defaultOptions: {
    queries: {
      staleTime: 30_000,
      refetchOnWindowFocus: false,
      retry: 1,
    },
  },
});

type NavTab = 'home' | 'transactions' | 'budgets' | 'goals' | 'family' | 'assistant' | 'settings' | 'admin';

function AppShell() {
  const { user, statusMessage, clearStatusMessage } = useAuth();
  const qc = useQueryClient();
  const [entryStep, setEntryStep] = useState<'landing' | 'login' | 'register'>('landing');
  const [activeTab, setActiveTab] = useState<NavTab>('home');
  const [darkMode, setDarkMode] = useState(false);
  const [activeWorkspace, setActiveWorkspace] = useState<WorkspaceItem | null>(null);
  const [showAddModal, setShowAddModal] = useState(false);
  const [showNotifications, setShowNotifications] = useState(false);

  const { data: workspaces } = useQuery({
    queryKey: ['workspaces'],
    enabled: Boolean(user),
    queryFn: () => apiFetch<WorkspaceItem[]>('/api/v1/workspaces'),
  });

  const { data: notifications } = useQuery({
    queryKey: ['notifications'],
    enabled: Boolean(user),
    queryFn: () =>
      apiFetch<{ id: string; title: string; body: string; readFlag: boolean }[]>('/api/v1/notifications'),
  });

  const markReadMutation = useMutation({
    mutationFn: (id: string) => apiFetch(`/api/v1/notifications/${id}/read`, { method: 'POST' }),
    onSuccess: () => qc.invalidateQueries({ queryKey: ['notifications'] }),
  });

  const unreadCount = notifications?.filter((n) => !n.readFlag).length ?? 0;

  if (!user) {
    if (entryStep === 'landing') {
      return <LandingPage onGetStarted={(mode) => setEntryStep(mode ?? 'login')} />;
    }
    return <AuthScreen initialMode={entryStep} onBack={() => setEntryStep('landing')} />;
  }

  const toggleDark = () => {
    setDarkMode((prev) => {
      const next = !prev;
      document.documentElement.classList.toggle('dark', next);
      return next;
    });
  };

  const navItems: { id: NavTab; label: string; icon: typeof Home }[] = [
    { id: 'home', label: 'Home', icon: Home },
    { id: 'transactions', label: 'Transactions', icon: ArrowLeftRight },
    { id: 'budgets', label: 'Budgets', icon: PieChart },
    { id: 'goals', label: 'Goals', icon: Target },
    { id: 'family', label: 'Family', icon: Users },
    { id: 'assistant', label: 'Assistant', icon: Sparkles },
    { id: 'settings', label: 'Settings', icon: Settings },
    ...(user.role === 'ADMIN' ? [{ id: 'admin' as const, label: 'Admin', icon: ShieldAlert }] : []),
  ];

  const openAddTransaction = () => {
    setActiveTab('transactions');
    setShowAddModal(true);
  };

  return (
    <div className="min-h-screen flex flex-col md:flex-row bg-[#F7F9FF] dark:bg-[#0B141C] text-[#141C25] dark:text-[#DAE3EF]">
      {/* Desktop Sidebar */}
      <aside className="hidden md:flex md:w-60 md:flex-col border-r border-[#BFC8CC]/40 dark:border-[#2D363E] bg-white dark:bg-[#141C25] p-4 gap-6">
        <div className="flex items-center gap-2.5 px-2">
          <div className="w-9 h-9 rounded-full overflow-hidden ring-1 ring-[#855400]/40 shadow-xs shrink-0 bg-[#FAF6EE]">
            <img
              src="/logo.jpg"
              alt="PennyWise"
              className="w-full h-full object-cover scale-125"
            />
          </div>
          <span className="font-semibold text-lg tracking-tight">PennyWise</span>
        </div>

        <button
          onClick={openAddTransaction}
          className="w-full min-h-[44px] rounded-lg bg-[#004352] dark:bg-[#90D0E5] text-white dark:text-[#003642] font-medium flex items-center justify-center gap-2 hover:opacity-95 transition"
        >
          <Plus className="w-4 h-4" />
          Add transaction
        </button>

        <nav className="flex flex-col gap-1">
          {navItems.map((item) => {
            const Icon = item.icon;
            const active = activeTab === item.id;
            return (
              <button
                key={item.id}
                onClick={() => setActiveTab(item.id)}
                className={`min-h-[44px] px-3 rounded-lg flex items-center gap-3 text-sm font-medium transition ${
                  active
                    ? 'bg-[#E6EFFA] dark:bg-[#222B33] text-[#004352] dark:text-[#90D0E5]'
                    : 'text-[#40484B] dark:text-[#BFC8CC] hover:bg-[#ECF4FF] dark:hover:bg-[#182029]'
                }`}
              >
                <Icon className="w-4 h-4" />
                {item.label}
              </button>
            );
          })}
        </nav>
      </aside>

      {/* Main Content */}
      <div className="flex-1 flex flex-col pb-20 md:pb-0">
        <header className="h-16 px-4 md:px-8 border-b border-[#BFC8CC]/40 dark:border-[#2D363E] bg-white/80 dark:bg-[#141C25]/80 backdrop-blur flex items-center justify-between">
          <div className="flex items-center gap-2">
            <div className="md:hidden w-8 h-8 rounded-full overflow-hidden ring-1 ring-[#855400]/40 shrink-0 bg-[#FAF6EE]">
              <img
                src="/logo.jpg"
                alt="PennyWise"
                className="w-full h-full object-cover scale-125"
              />
            </div>
            <button
              onClick={() => {
                if (activeWorkspace) {
                  setActiveWorkspace(null);
                } else if (workspaces && workspaces.length > 0) {
                  setActiveWorkspace(workspaces[0]);
                } else {
                  setActiveTab('family');
                }
              }}
              className="min-h-[44px] px-3 rounded-lg bg-[#ECF4FF] dark:bg-[#182029] text-sm font-medium flex items-center gap-2"
            >
            {activeWorkspace ? (
              <>
                <Users className="w-4 h-4 text-[#855400] dark:text-[#FEB95F]" />
                <span>Family: {activeWorkspace.name}</span>
              </>
            ) : (
              <>
                <Lock className="w-4 h-4 text-[#004352] dark:text-[#90D0E5]" />
                <span>Personal view</span>
              </>
            )}
            <ChevronDown className="w-4 h-4 opacity-60" />
            </button>
          </div>

          <div className="flex items-center gap-2 relative">
            <span className="hidden sm:inline-flex items-center px-2.5 py-1 rounded-full bg-[#ECF4FF] dark:bg-[#182029] text-xs font-medium">
              {user.fullName}
            </span>
            <button
              onClick={() => setShowNotifications((v) => !v)}
              aria-label="Notifications"
              className="min-h-[44px] min-w-[44px] rounded-lg flex items-center justify-center hover:bg-[#ECF4FF] dark:hover:bg-[#182029] relative"
            >
              <Bell className="w-5 h-5" />
              {unreadCount > 0 && (
                <span className="absolute top-2 right-2 w-2 h-2 rounded-full bg-[#BA1A1A]" />
              )}
            </button>
            <button
              onClick={toggleDark}
              aria-label="Toggle dark mode"
              className="min-h-[44px] min-w-[44px] rounded-lg flex items-center justify-center hover:bg-[#ECF4FF] dark:hover:bg-[#182029]"
            >
              {darkMode ? <Sun className="w-5 h-5" /> : <Moon className="w-5 h-5" />}
            </button>

            {showNotifications && (
              <div className="absolute right-0 top-14 w-80 rounded-[10px] bg-white dark:bg-[#141C25] border border-[#BFC8CC]/40 dark:border-[#2D363E] shadow-lg p-3 z-40 space-y-2">
                <p className="text-xs font-semibold">Notifications</p>
                {notifications && notifications.length > 0 ? (
                  notifications.map((n) => (
                    <div
                      key={n.id}
                      onClick={() => !n.readFlag && markReadMutation.mutate(n.id)}
                      className={`p-2 rounded-lg text-xs cursor-pointer ${
                        n.readFlag ? 'opacity-60' : 'bg-[#ECF4FF] dark:bg-[#182029]'
                      }`}
                    >
                      <p className="font-medium">{n.title}</p>
                      <p className="opacity-80">{n.body}</p>
                    </div>
                  ))
                ) : (
                  <p className="text-xs opacity-60">All caught up.</p>
                )}
              </div>
            )}
          </div>
        </header>

        <main className="p-4 md:p-8 max-w-5xl w-full mx-auto space-y-4">
          {statusMessage && (
            <div className="p-3 rounded-lg bg-[#D2F4E0] text-[#0B3B24] text-sm flex items-center justify-between">
              <span>{statusMessage}</span>
              <button onClick={clearStatusMessage} className="text-xs font-medium underline ml-4">
                Dismiss
              </button>
            </div>
          )}
          {activeTab === 'home' && <DashboardView onOpenAdd={openAddTransaction} />}
          {activeTab === 'transactions' && (
            <TransactionsView
              showAddModal={showAddModal}
              setShowAddModal={setShowAddModal}
              activeWorkspaceId={activeWorkspace?.id ?? null}
            />
          )}
          {activeTab === 'budgets' && <BudgetsView />}
          {activeTab === 'goals' && <GoalsView />}
          {activeTab === 'family' && (
            <FamilyView onSelectWorkspace={(ws) => setActiveWorkspace(ws)} />
          )}
          {activeTab === 'assistant' && <AiAssistantView />}
          {activeTab === 'settings' && <SettingsView />}
          {activeTab === 'admin' && user.role === 'ADMIN' && <AdminView />}
        </main>
      </div>

      {/* Mobile Bottom Navigation */}
      <nav className="md:hidden fixed bottom-0 inset-x-0 min-h-16 pb-safe bg-white dark:bg-[#141C25] border-t border-[#BFC8CC]/40 dark:border-[#2D363E] flex items-center justify-around px-2">
        <button onClick={() => setActiveTab('home')} className="min-h-[44px] min-w-[44px] flex flex-col items-center justify-center text-xs">
          <Home className="w-5 h-5" />
          <span>Home</span>
        </button>
        <button onClick={() => setActiveTab('transactions')} className="min-h-[44px] min-w-[44px] flex flex-col items-center justify-center text-xs">
          <ArrowLeftRight className="w-5 h-5" />
          <span>Activity</span>
        </button>
        <button
          onClick={openAddTransaction}
          aria-label="Add transaction"
          className="w-12 h-12 -mt-5 rounded-full bg-[#004352] dark:bg-[#90D0E5] text-white dark:text-[#003642] flex items-center justify-center shadow-lg"
        >
          <Plus className="w-6 h-6" />
        </button>
        <button onClick={() => setActiveTab('budgets')} className="min-h-[44px] min-w-[44px] flex flex-col items-center justify-center text-xs">
          <PieChart className="w-5 h-5" />
          <span>Budgets</span>
        </button>
        <button onClick={() => setActiveTab('settings')} className="min-h-[44px] min-w-[44px] flex flex-col items-center justify-center text-xs">
          <Settings className="w-5 h-5" />
          <span>Settings</span>
        </button>
      </nav>
    </div>
  );
}

export function App() {
  return (
    <QueryClientProvider client={queryClient}>
      <AuthProvider>
        <AppShell />
      </AuthProvider>
    </QueryClientProvider>
  );
}

export default App;
