# PennyWise — Final Design Report &amp; Screen Inventory

**Product:** PennyWise (Personal &amp; Family Finance App)  
**Core Promise:** *"The simplest trustworthy place for a person or a family to understand their money."*  
**Design System:** Clear Horizon (`DESIGN.md`, `tailwind.config.js`, `components/`)  
**Platforms:** Responsive Web (Desktop-first, 1280px+) &amp; Mobile (iOS / Android via Capacitor, 390px+)  
**Scope:** 47 High-Fidelity Screens across Groups A–F + 5 Reusable Component Sticker Sheets

---

## 1. Visual Direction &amp; Design System Summary

Selected direction: **Option 2 — Clear Horizon** (crisp Nordic utility, calm clarity, zero alarmist clutter).

- **Color Architecture (Light &amp; Dark Mode via `darkMode: 'class'`)**
  - **Primary:** Deep Teal (`#004352` light / `#90D0E5` dark) for primary actions, active navigation, and trust anchors.
  - **Semantic Status (Color + Icon + Text):** Success (`#1B6B46` / `#D2F4E0`), Warning (`#885200` / `#FFDDBB`), Error (`#BA1A1A` / `#FFDAD5`), Info/Tertiary (`#2F3B65`). Never relies on color alone.
  - **Surfaces:** Tonal layering (`#F7F9FF` canvas → `#FFFFFF` elevated cards → `#ECF4FF` low containers; dark mode `#0B141C` → `#141C25` → `#182029`).
- **Typography &amp; Money Formatting**
  - **Headlines:** `Wix Madefor Display`
  - **UI &amp; Body:** `Instrument Sans`
  - **Money &amp; Numerals:** `Spline Sans Mono` with `tabular-nums`, explicit currency code/symbol (`$`, `USD`), and clear `+` / `−` treatment.
- **Spacing, Radii &amp; Touch Targets**
  - Strict **8px grid** (`4 / 8 / 16 / 24 / 32px` gutters), `10px` card radius, `8px` button/input radius, `6px` badge radius, and **44px minimum tap targets** (`min-h-tap-min`) on all mobile interactive elements.

---

## 2. Shared App-Shell &amp; Platform Adaptation

| Pattern | Web (Desktop-first `1280px+`) | Mobile (`390px` Capacitor iOS/Android) |
| :--- | :--- | :--- |
| **Primary Navigation** | Fixed `w-60` left sidebar (`Home`, `Transactions`, `Budgets`, `Goals`, `Family`, `Assistant` + `Add transaction`) | Fixed bottom tab bar (`Home`, `Activity`, center `+` FAB, `Budgets`/`Family`, `Assistant`) |
| **Context Switching** | Top bar workspace switcher (`Personal view` ↔ `Family: Miller Household`), dark-mode toggle, notifications, avatar | Top bar workspace pill + dark-mode toggle + avatar; task flows use back-button headers |
| **Overlays &amp; Entry** | Centered dialogs &amp; side panels | Native-style bottom sheets with safe-area padding |

---

## 3. Core Design Principles Applied

1. **Fast Entry (&lt; 30 seconds):** Reachable via the persistent `+` FAB on mobile and sidebar CTA on web (`B8 Fast Entry`), with quick amount keypad, smart category chips, and one-tap privacy tagging.
2. **Privacy Is Always Visible:** Every transaction, budget, goal, and insight carries an explicit `Private` (lock icon) or `Shared` (group icon) badge, owner attribution, and reversible sharing confirmation (`C21–C22`).
3. **Trust Through Clarity (AI Boundaries):** AI Assistant requires explicit opt-in (`D24`), displays data-scope badges, and renders every AI-proposed edit or categorization as a reviewable card with **Accept / Edit / Dismiss** actions (`D25–D26`).
4. **Role-Aware Controls:** Workspace Owner, Manager, Contributor, Viewer, and Platform Admin roles hide or disable unauthorized actions with plain-language explanations (`C18`, `F34`).
5. **Strict Admin Boundary:** Platform Admin (`F34`) is web-only and explicitly locks out all private financial records, exposing only workspace metadata, moderation queues, and audit flags.

---

## 4. Complete Screen Inventory (`FR-01` – `FR-34`)

### Group A — Onboarding &amp; First-Run

| ID | Flow / Feature | Mobile Screen | Web Screen |
| :--- | :--- | :--- | :--- |
| `FR-01`–`FR-03` | Auth, Sign-Up &amp; Email Verification | `screens/a1-auth-mobile/AuthMobile.html` | `screens/a1-auth-web/AuthWeb.html` |
| `FR-04` | First-Run Setup (Currency, Goal, Workspace) | `screens/a4-setup-mobile/FirstRunSetupMobile.html` | `screens/a4-setup-web/FirstRunSetupWeb.html` |
| `FR-05` | Empty Dashboard &amp; Guided Start | `screens/a5-empty-dashboard-mobile/EmptyDashboardMobile.html` | `screens/a5-empty-dashboard-web/EmptyDashboardWeb.html` |

### Group B — Personal Finance Core

| ID | Flow / Feature | Mobile Screen | Web Screen |
| :--- | :--- | :--- | :--- |
| `FR-06` | Monthly Dashboard &amp; Cashflow | `screens/b6-dashboard-mobile/DashboardMobile.html` | `screens/b6-dashboard-web/DashboardWeb.html` |
| `FR-07` | Transactions Ledger &amp; Filters | `screens/b7-transactions-mobile/TransactionsMobile.html` | `screens/b7-transactions-web/TransactionsWeb.html` |
| `FR-08` | Fast Entry Transaction | `screens/b8-add-transaction-mobile/AddTransactionMobile.html` | *(Drawer / Modal from `B6`/`B7`)* |
| `FR-09` | Transaction Detail &amp; Audit | *(Sheet from `B7`)* | `screens/b9-transaction-detail-web/TransactionDetailWeb.html` |
| `FR-10`–`FR-11` | Recurring Rules &amp; Categories | *(Linked from `B7`/`B12`)* | `screens/b10-recurring-categories-web/RecurringAndCategoriesWeb.html` |
| `FR-12` | Budgets &amp; Category Caps | `screens/b12-budgets-mobile/BudgetsMobile.html` | `screens/b12-budgets-web/BudgetsWeb.html` |
| `FR-13` | Savings Goals | `screens/b13-goals-mobile/GoalsMobile.html` | *(Integrated / Tab in `B12`/`B14`)* |
| `FR-14`–`FR-15` | Insights &amp; CSV/PDF Export | `screens/b15-export-mobile/ExportMobile.html` | `screens/b14-insights-export-web/InsightsAndExportWeb.html` |

### Group C — Family Workspace &amp; Sharing

| ID | Flow / Feature | Mobile Screen | Web Screen |
| :--- | :--- | :--- | :--- |
| `FR-16` | Create Family Workspace | `screens/c16-create-workspace-mobile/CreateWorkspaceMobile.html` | `screens/c16-create-workspace-web/CreateWorkspaceWeb.html` |
| `FR-17` | Family Workspace Home | `screens/c17-workspace-home-mobile/WorkspaceHomeMobile.html` | `screens/c17-workspace-home-web/WorkspaceHomeWeb.html` |
| `FR-18`, `FR-20` | Members, Roles &amp; Pending Invites | `screens/c18-members-invites-mobile/MembersAndInvitesMobile.html` | `screens/c18-members-invites-web/MembersAndInvitesWeb.html` |
| `FR-19` | Accept Workspace Invitation | `screens/c19-accept-invite-mobile/AcceptInviteMobile.html` | `screens/c19-accept-invite-web/AcceptInviteWeb.html` |
| `FR-21`–`FR-22` | Share Record &amp; Shared Records | `screens/c21-share-record-mobile/ShareRecordMobile.html` | `screens/c21-share-record-web/ShareRecordWeb.html` |
| `FR-23` | Workspace Activity Audit Trail | `screens/c23-audit-trail-mobile/AuditTrailMobile.html` | `screens/c23-audit-trail-web/AuditTrailWeb.html` |

### Group D — AI Finance Assistant

| ID | Flow / Feature | Mobile Screen | Web Screen |
| :--- | :--- | :--- | :--- |
| `FR-24` | AI Opt-In Consent &amp; Scope | `screens/d24-ai-consent-mobile/AiConsentMobile.html` | `screens/d24-ai-consent-web/AiConsentWeb.html` |
| `FR-25`–`FR-26` | AI Chat &amp; Reviewable Suggestions | `screens/d25-ai-chat-mobile/AiChatMobile.html` | `screens/d25-ai-chat-web/AiChatWeb.html` |
| `FR-27` | AI Conversation History | `screens/d27-ai-history-mobile/AiHistoryMobile.html` | `screens/d27-ai-history-web/AiHistoryWeb.html` |

### Group E — Settings, Privacy &amp; System States

| ID | Flow / Feature | Mobile Screen | Web Screen |
| :--- | :--- | :--- | :--- |
| `FR-28` | Profile &amp; Preferences | `screens/e28-profile-mobile/ProfileMobile.html` | `screens/e28-profile-web/ProfileWeb.html` |
| `FR-29` | Privacy, AI Controls &amp; Account Deletion | `screens/e29-privacy-data-mobile/PrivacyDataMobile.html` | `screens/e29-privacy-data-web/PrivacyDataWeb.html` |
| `FR-30` | Active Sessions &amp; Devices | `screens/e30-sessions-mobile/SessionsMobile.html` | `screens/e30-sessions-web/SessionsWeb.html` |
| `FR-31` | Notification Preferences | `screens/e31-notifications-mobile/NotificationsMobile.html` | `screens/e31-notifications-web/NotificationsWeb.html` |
| `FR-32`–`FR-33` | App Update, Offline &amp; Error States | `screens/e32-system-states-mobile/SystemStatesMobile.html` | `screens/e32-system-states-web/SystemStatesWeb.html` |

### Group F — Platform Admin

| ID | Flow / Feature | Mobile Screen | Web Screen |
| :--- | :--- | :--- | :--- |
| `FR-34` | Platform Support &amp; Moderation Console | *(Web Only)* | `screens/f34-admin-web/AdminWeb.html` |

---

## 5. Quality Assurance &amp; Verification

All **47 screens** were audited with `design-checker` across both `mobile` (`390px`) and `laptop` (`1280px`) viewports:

- **Rendered Errors:** `0` (overflow, overlap, contrast, wrapping, cross-screen drift)
- **Code Errors:** `0` (design tokens, Tailwind config compliance, fonts, navigation)
- **Result:** `VERDICT: CLEAN` across Batches 1, 2, 3, and 4.

