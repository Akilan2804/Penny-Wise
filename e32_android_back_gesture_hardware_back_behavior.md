# E32 · Android Back Gesture & Hardware Back Behavior

This note defines how PennyWise (Mobile) handles Android's system back button and predictive back gesture across sheets, modals, flows, and root tabs.

## 1. Bottom Sheets & Modals (e.g., B8 Add Transaction, B12/B13 Plan Form, Share Record Sheet)
- **Single back gesture** dismisses the sheet or modal.
- **Dirty form guard**: If the user has entered or edited unsaved fields (amount, merchant, budget limit, goal target), back triggers an inline confirmation dialog (`Discard unsaved changes?` — **Keep editing** / **Discard**) instead of silently losing input.
- **Destructive confirmation modals** (e.g., C20 Ownership Transfer, E29 Account Deletion): Back cancels and closes the dialog without executing the destructive action.

## 2. Detail & Sub-Screens (e.g., B9 Transaction Detail, B10 Recurring, B14 Insights, E29 Privacy)
- Pops the current screen from the stack and returns to the exact scroll position and active filter state of the parent screen.

## 3. Root Bottom-Navigation Tabs (Home, Activity, Plan/Family, Assistant)
- Back on a non-Home root tab (`Activity`, `Plan`, `Family`, `Assistant`) switches to **Home** (`B6 Dashboard`) first, rather than exiting the app immediately.
- Back on **Home** (`B6 Dashboard`) exits the app (or backgrounds it on Android 12+).

## 4. Blocking / Error States (C19 Invite Conflict, C20 Suspended Member, E31 Deep-Link Error)
- Back returns to the user's Personal Dashboard if signed in, or exits to the launching app/browser if opened from an external deep link.
