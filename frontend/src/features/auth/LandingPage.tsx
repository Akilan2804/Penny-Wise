import { useState } from 'react';
import { Lock, Users, Sparkles, PieChart, ArrowRight, ShieldCheck } from 'lucide-react';

export function LandingPage({ onGetStarted }: { onGetStarted: (mode?: 'login' | 'register') => void }) {
  const [showDetails, setShowDetails] = useState(false);

  return (
    <div className="min-h-screen bg-[#DCE8F2] dark:bg-[#0B141C] flex items-center justify-center p-4 sm:p-8">
      <div className="w-full max-w-6xl rounded-2xl bg-white dark:bg-[#141C25] shadow-xl border border-[#BFC8CC]/40 dark:border-[#2D363E] overflow-hidden">
        {/* Header */}
        <header className="px-6 sm:px-10 h-20 border-b border-[#BFC8CC]/30 dark:border-[#2D363E] flex items-center justify-between">
          <div className="flex items-center gap-3">
            <div className="w-10 h-10 rounded-full overflow-hidden ring-1 ring-[#855400]/40 shrink-0 bg-[#FAF6EE]">
              <img src="/logo.jpg" alt="PennyWise" className="w-full h-full object-cover scale-125" />
            </div>
            <span className="text-xl font-bold tracking-tight text-[#004352] dark:text-[#90D0E5]">
              PennyWise
            </span>
          </div>

          <div className="flex items-center gap-2">
            <button
              onClick={() => onGetStarted('login')}
              className="min-h-[44px] px-4 rounded-lg text-sm font-medium text-[#004352] dark:text-[#90D0E5] hover:bg-[#ECF4FF] dark:hover:bg-[#182029]"
            >
              Sign in
            </button>
            <button
              onClick={() => onGetStarted('register')}
              className="min-h-[44px] px-4 rounded-lg bg-[#004352] dark:bg-[#90D0E5] text-white dark:text-[#003642] text-sm font-medium hover:opacity-95"
            >
              Get Started
            </button>
          </div>
        </header>

        {/* Hero Section */}
        <div className="px-6 sm:px-10 py-12 lg:py-16 grid grid-cols-1 lg:grid-cols-12 gap-10 items-center">
          <div className="lg:col-span-5 space-y-6">
            <div className="inline-flex items-center gap-2 px-3 py-1 rounded-full bg-[#ECF4FF] dark:bg-[#182029] text-xs font-medium text-[#004352] dark:text-[#90D0E5]">
              <Lock className="w-3.5 h-3.5" />
              Personal &amp; Family Finance · Private by Default
            </div>

            <h1 className="text-3xl sm:text-4xl font-extrabold tracking-tight text-[#141C25] dark:text-white leading-tight">
              MONEY MANAGEMENT
            </h1>

            <p className="text-sm sm:text-base text-[#40484B] dark:text-[#BFC8CC] leading-relaxed">
              The simplest trustworthy place for you and your family to understand your money. Track
              daily expenses, set category budgets, reach savings goals, and share only what you
              choose—with an opt-in AI Finance Assistant.
            </p>

            <div className="flex flex-wrap items-center gap-3 pt-2">
              <button
                onClick={() => onGetStarted('register')}
                className="min-h-[44px] px-6 rounded-lg bg-[#2F3B65] dark:bg-[#90D0E5] text-white dark:text-[#003642] text-sm font-semibold inline-flex items-center gap-2 hover:opacity-95 shadow-sm"
              >
                Get Started
                <ArrowRight className="w-4 h-4" />
              </button>
              <button
                onClick={() => setShowDetails((v) => !v)}
                className="min-h-[44px] px-5 rounded-lg border border-[#BFC8CC] dark:border-[#2D363E] text-sm font-medium hover:bg-[#ECF4FF] dark:hover:bg-[#182029]"
              >
                {showDetails ? 'Hide Details' : 'Learn More'}
              </button>
            </div>
          </div>

          {/* Vector Illustration */}
          <div className="lg:col-span-7 flex justify-center">
            <svg
              viewBox="0 0 640 420"
              className="w-full max-w-xl h-auto"
              role="img"
              aria-label="PennyWise money management illustration"
            >
              {/* Soft ground */}
              <ellipse cx="330" cy="378" rx="250" ry="18" fill="#DCE8F2" className="dark:opacity-20" />

              {/* Main dashboard board */}
              <rect x="130" y="55" width="380" height="230" rx="12" fill="#EAF2FA" stroke="#BFC8CC" strokeWidth="2" />
              {/* Top chart card */}
              <rect x="148" y="74" width="210" height="120" rx="8" fill="#FFFFFF" />
              <polyline
                points="166,166 205,134 242,148 285,108 320,122 342,92"
                fill="none"
                stroke="#004352"
                strokeWidth="4"
                strokeLinecap="round"
                strokeLinejoin="round"
              />
              <circle cx="205" cy="134" r="4" fill="#FEB95F" />
              <circle cx="285" cy="108" r="4" fill="#FEB95F" />
              <circle cx="342" cy="92" r="5" fill="#1B6B46" />

              {/* Right analytics card */}
              <rect x="372" y="74" width="122" height="120" rx="8" fill="#FFFFFF" />
              <circle cx="412" cy="136" r="24" fill="none" stroke="#E6EFFA" strokeWidth="10" />
              <circle
                cx="412"
                cy="136"
                r="24"
                fill="none"
                stroke="#004352"
                strokeWidth="10"
                strokeDasharray="95 150"
              />
              <circle cx="464" cy="136" r="18" fill="none" stroke="#FEB95F" strokeWidth="8" />

              {/* Floating currency badge */}
              <circle cx="102" cy="180" r="26" fill="#004352" />
              <text x="102" y="188" textAnchor="middle" fill="#FFFFFF" fontSize="24" fontWeight="bold">
                $
              </text>

              {/* Vault / Security box */}
              <rect x="265" y="218" width="110" height="96" rx="10" fill="#2F3B65" />
              <circle cx="320" cy="266" r="22" fill="#90D0E5" />
              <circle cx="320" cy="266" r="10" fill="#2F3B65" />

              {/* Desk */}
              <rect x="215" y="314" width="215" height="10" rx="5" fill="#BFC8CC" />

              {/* Left person */}
              <circle cx="188" cy="206" r="14" fill="#141C25" />
              <path d="M172 224 C172 224 205 224 205 256 L196 292 L176 292 Z" fill="#004352" />
              <line x1="180" y1="292" x2="164" y2="365" stroke="#2F3B65" strokeWidth="10" strokeLinecap="round" />
              <line x1="194" y1="292" x2="206" y2="365" stroke="#2F3B65" strokeWidth="10" strokeLinecap="round" />

              {/* Right person */}
              <circle cx="515" cy="196" r="14" fill="#141C25" />
              <rect x="498" y="214" width="34" height="68" rx="10" fill="#855400" />
              <line x1="507" y1="282" x2="504" y2="365" stroke="#2F3B65" strokeWidth="10" strokeLinecap="round" />
              <line x1="523" y1="282" x2="528" y2="365" stroke="#2F3B65" strokeWidth="10" strokeLinecap="round" />
            </svg>
          </div>
        </div>

        {/* Expandable Feature Details */}
        {showDetails && (
          <div className="px-6 sm:px-10 pb-10 pt-4 border-t border-[#BFC8CC]/30 dark:border-[#2D363E] grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
            <div className="p-4 rounded-xl bg-[#F7F9FF] dark:bg-[#182029] space-y-1.5">
              <PieChart className="w-5 h-5 text-[#004352] dark:text-[#90D0E5]" />
              <h3 className="text-sm font-semibold">Budgets &amp; Goals</h3>
              <p className="text-xs text-[#40484B] dark:text-[#BFC8CC]">
                Track monthly spending limits, threshold alerts, and savings milestones.
              </p>
            </div>
            <div className="p-4 rounded-xl bg-[#F7F9FF] dark:bg-[#182029] space-y-1.5">
              <Users className="w-5 h-5 text-[#855400] dark:text-[#FEB95F]" />
              <h3 className="text-sm font-semibold">Family Workspaces</h3>
              <p className="text-xs text-[#40484B] dark:text-[#BFC8CC]">
                Keep personal finances private and share selected records with family.
              </p>
            </div>
            <div className="p-4 rounded-xl bg-[#F7F9FF] dark:bg-[#182029] space-y-1.5">
              <Sparkles className="w-5 h-5 text-[#2F3B65] dark:text-[#B8C5F7]" />
              <h3 className="text-sm font-semibold">AI Finance Assistant</h3>
              <p className="text-xs text-[#40484B] dark:text-[#BFC8CC]">
                Opt-in insights grounded strictly in your authorized records.
              </p>
            </div>
            <div className="p-4 rounded-xl bg-[#F7F9FF] dark:bg-[#182029] space-y-1.5">
              <ShieldCheck className="w-5 h-5 text-[#1B6B46]" />
              <h3 className="text-sm font-semibold">Bank-Grade Security</h3>
              <p className="text-xs text-[#40484B] dark:text-[#BFC8CC]">
                Rotating refresh tokens, role-based access, and full audit trails.
              </p>
            </div>
          </div>
        )}
      </div>
    </div>
  );
}
