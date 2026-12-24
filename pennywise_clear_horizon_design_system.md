---
name: "PennyWise — Clear Horizon"
description: "Calm, structured, trustworthy personal and family finance design system supporting web and mobile (iOS/Android) in light and dark modes."
---

## Overview

PennyWise ("The simplest trustworthy place for a person or a family to understand their money") uses the **Clear Horizon** direction: crisp Nordic utility with quiet confidence. It avoids both sterile corporate-bank heaviness and playful-cartoon aesthetics.

- **Audience:** Solo trackers, family workspace organizers, family members (manager, contributor, viewer), and internal platform admins.
- **Emotional tone:** Calm, transparent, reassuring, never stressful or alarmist.
- **Core rules:** Every record clearly displays its privacy scope (`Private` or `Shared`), status is always conveyed with color + icon + text (never color alone), mobile tap targets are at least `44px`, and no other member's private financial data is ever shown in shared or admin views.

## Colors

Clear Horizon pairs a deep Ocean Teal primary (`#004352` light / `#90D0E5` dark) with warm Ochre secondary accents (`#855400` / `#FEB95F`), Indigo-Slate tertiary (`#2F3B65` / `#B8C5F7`), and cool-mist neutrals (`#F7F9FF` light / `#0B141C` dark).

- **Primary:** Core actions, active navigation, and primary financial summaries.
- **Secondary:** Warm highlights, shared family workspace indicators, and goal milestones.
- **Tertiary:** AI assistant surfaces and analytical insights.
- **Success / Warning / Error:** Semantic state only—paired with icons and text labels.

```yaml
colors:
  success: "#1B6B46"
  on-success: "#FFFFFF"
  success-container: "#D2F4E0"
  on-success-container: "#0B3B24"
  light:
    primary: "#004352"
    on-primary: "#FFFFFF"
    primary-container: "#0F5C6E"
    on-primary-container: "#93D2E7"
    secondary: "#855400"
    on-secondary: "#FFFFFF"
    secondary-container: "#FEB95F"
    on-secondary-container: "#744900"
    tertiary: "#2F3B65"
    on-tertiary: "#FFFFFF"
    tertiary-container: "#46527E"
    on-tertiary-container: "#BBC7F9"
    error: "#BA1A1A"
    on-error: "#FFFFFF"
    error-container: "#FFDAD5"
    on-error-container: "#930009"
    warning: "#885200"
    on-warning: "#FFFFFF"
    warning-container: "#FFDDBB"
    on-warning-container: "#2B1700"
    background: "#F7F9FF"
    on-background: "#141C25"
    surface: "#F7F9FF"
    surface-dim: "#D2DBE6"
    surface-bright: "#F7F9FF"
    surface-container-lowest: "#FFFFFF"
    surface-container-low: "#ECF4FF"
    surface-container: "#E6EFFA"
    surface-container-high: "#E0E9F5"
    surface-container-highest: "#DAE3EF"
    on-surface: "#141C25"
    surface-variant: "#DBE4E8"
    on-surface-variant: "#40484B"
    outline: "#70787C"
    outline-variant: "#BFC8CC"
    inverse-surface: "#29313A"
    inverse-on-surface: "#E9F2FD"
    inverse-primary: "#90D0E5"
    shadow: "#000000"
    scrim: "#000000"
  dark:
    primary: "#90D0E5"
    on-primary: "#003642"
    primary-container: "#0F5C6E"
    on-primary-container: "#93D2E7"
    secondary: "#FEB95F"
    on-secondary: "#462A00"
    secondary-container: "#8E5A00"
    on-secondary-container: "#FFDFBB"
    tertiary: "#B8C5F7"
    on-tertiary: "#222E57"
    tertiary-container: "#46527E"
    on-tertiary-container: "#BBC7F9"
    error: "#FFB4AB"
    on-error: "#690004"
    error-container: "#930009"
    on-error-container: "#FFDAD5"
    warning: "#FFB867"
    on-warning: "#482900"
    warning-container: "#673D00"
    on-warning-container: "#FFDDBB"
    background: "#0B141C"
    on-background: "#DAE3EF"
    surface: "#0B141C"
    surface-dim: "#0B141C"
    surface-bright: "#313A43"
    surface-container-lowest: "#060F17"
    surface-container-low: "#141C25"
    surface-container: "#182029"
    surface-container-high: "#222B33"
    surface-container-highest: "#2D363E"
    on-surface: "#DAE3EF"
    surface-variant: "#40484B"
    on-surface-variant: "#BFC8CC"
    outline: "#899296"
    outline-variant: "#40484B"
    inverse-surface: "#DAE3EF"
    inverse-on-surface: "#29313A"
    inverse-primary: "#206679"
    shadow: "#000000"
    scrim: "#000000"
```

## Typography

Clear Horizon uses **Wix Madefor Display** for headings, **Instrument Sans** for body and UI controls, and **Spline Sans Mono** for all monetary amounts, percentages, and tabular figures (`tabular-nums`).

- **Money typography:** Every monetary amount uses `font-mono` with `tabular-nums`, explicit currency symbol/code, and clear `+` / `−` sign treatment.
- **Mobile scaling:** Display and headline levels above `32px` include `-mobile` tokens for `390px` viewports.

```yaml
typography:
  display-lg:
    fontFamily: "Wix Madefor Display"
    fontSize: 40px
    fontWeight: 700
    lineHeight: 48px
    letterSpacing: -0.5px
  display-lg-mobile:
    fontFamily: "Wix Madefor Display"
    fontSize: 30px
    fontWeight: 700
    lineHeight: 36px
    letterSpacing: -0.25px
  headline-lg:
    fontFamily: "Wix Madefor Display"
    fontSize: 32px
    fontWeight: 600
    lineHeight: 40px
    letterSpacing: -0.25px
  headline-md:
    fontFamily: "Wix Madefor Display"
    fontSize: 24px
    fontWeight: 600
    lineHeight: 32px
    letterSpacing: -0.15px
  headline-sm:
    fontFamily: "Wix Madefor Display"
    fontSize: 20px
    fontWeight: 600
    lineHeight: 28px
    letterSpacing: 0px
  title-lg:
    fontFamily: "Instrument Sans"
    fontSize: 18px
    fontWeight: 600
    lineHeight: 26px
    letterSpacing: 0px
  title-md:
    fontFamily: "Instrument Sans"
    fontSize: 16px
    fontWeight: 600
    lineHeight: 24px
    letterSpacing: 0px
  body-lg:
    fontFamily: "Instrument Sans"
    fontSize: 16px
    fontWeight: 400
    lineHeight: 24px
    letterSpacing: 0px
  body-md:
    fontFamily: "Instrument Sans"
    fontSize: 14px
    fontWeight: 400
    lineHeight: 20px
    letterSpacing: 0px
  body-sm:
    fontFamily: "Instrument Sans"
    fontSize: 12px
    fontWeight: 400
    lineHeight: 16px
    letterSpacing: 0.1px
  label-lg:
    fontFamily: "Instrument Sans"
    fontSize: 14px
    fontWeight: 600
    lineHeight: 20px
    letterSpacing: 0.1px
  label-md:
    fontFamily: "Instrument Sans"
    fontSize: 12px
    fontWeight: 600
    lineHeight: 16px
    letterSpacing: 0.2px
  label-sm:
    fontFamily: "Instrument Sans"
    fontSize: 12px
    fontWeight: 600
    lineHeight: 14px
    letterSpacing: 0.25px
  mono-lg:
    fontFamily: "Spline Sans Mono"
    fontSize: 24px
    fontWeight: 600
    lineHeight: 32px
    letterSpacing: -0.25px
    fontFeature: "tnum"
  mono-md:
    fontFamily: "Spline Sans Mono"
    fontSize: 16px
    fontWeight: 600
    lineHeight: 24px
    letterSpacing: 0px
    fontFeature: "tnum"
  mono-sm:
    fontFamily: "Spline Sans Mono"
    fontSize: 13px
    fontWeight: 500
    lineHeight: 18px
    letterSpacing: 0px
    fontFeature: "tnum"
```

## Layout & Spacing

Built on a strict **8px grid** (with a `4px` half-step for compact badge padding).
- **Web (Desktop 1280px+):** Persistent `240px` left sidebar + `64px` top bar with workspace switcher, notifications, and account menu. Main content uses a 12-column responsive grid (`max-width: 1200px`) with `24px` gutters.
- **Tablet (768px–1023px):** Collapsible left rail, 8-column grid, `16px` gutters.
- **Mobile (390px, iOS/Android Capacitor):** Single-column fluid layout with `16px` horizontal margins, safe-area top/bottom insets, `44px` minimum tap targets, bottom tab bar (Home, Transactions, Budgets, Family, Assistant), and a prominent Add action.

```yaml
spacing:
  gutter-xs: 4px
  gutter-sm: 8px
  gutter-md: 16px
  gutter-lg: 24px
  gutter-xl: 32px
  section: 48px
  page-margin: 24px
  tap-min: 44px
```

## Elevation & Depth

Clear Horizon uses **tonal surface layering** (`surface` → `surface-container-low` → `surface-container-lowest`) paired with crisp `1px` `outline-variant` borders. Shadows are reserved strictly for floating bottom sheets, modals, and dropdown menus—never heavy drop shadows on static cards.

## Shapes

Structured, crisp Nordic geometry: `10px` cards, `8px` inputs and buttons, `6px` status and visibility badges, and `9999px` only for avatars and toggle switches.

```yaml
rounded:
  sm: 4px
  badge: 6px
  DEFAULT: 8px
  card: 10px
  lg: 12px
  xl: 16px
  full: 9999px
```

## Motion & Micro-interaction

Motion is crisp and understated. State changes respond in `100ms`; bottom sheets and modals decelerate smoothly over `240ms`. All animations respect `prefers-reduced-motion` and animate only `transform`, `opacity`, and color.

```yaml
motion:
  state-change:
    duration: 100ms
    delay: 0ms
    timingFunction: ease-out
  surface-enter:
    duration: 240ms
    delay: 0ms
    timingFunction: cubic-bezier(0.2, 0, 0, 1)
  surface-exit:
    duration: 150ms
    delay: 0ms
    timingFunction: cubic-bezier(0.3, 0, 1, 1)
```

## Voice & Content Strategy

- **Tone:** Plainspoken, calm, reassuring, never chatty or judgmental.
- **Capitalization:** Sentence case for headings, buttons, labels, and navigation items.
- **Terminology:** Use `Personal` and `Family workspace` (never "Shared vault"), `Private` and `Shared` (never "Public"), `Budget` and `Goal`.
- **Action labels:** Verb + object (`Add transaction`, `Create budget`, `Share with family`).
- **AI transparency:** AI outputs always carry an informational disclaimer ("Informational summary, not financial advice") and require explicit `Accept`, `Edit`, or `Dismiss`.

## Components

Component implementations live as individual HTML sticker sheet files in
`components/`. Each file contains the canonical, styled HTML components with
`<!-- COMPONENT: name -->` comment markers. Read each file before use.

- **Badge** → `@components/badge.html` — `badge-numeric`, `badge-dot`
- **Button** → `@components/button.html` — `button-primary`, `button-icon`, `button-with-icon`
- **Card** → `@components/card.html` — `card-elevated`, `card-action`, `card-interactive`, `card-interactive-2`
- **Input Field** → `@components/input-field.html` — `input-field-text`, `input-field-icon`
- **Modal** → `@components/modal.html` — `modal-standard`, `modal-alert`, `modal-drawer`
