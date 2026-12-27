# FinSight AI — Premium Product Redesign Specification
### Product Designer · UX Researcher · Google Material 3 · Fintech Design
#### Version 1.0 · For University Lecturer Demonstration

---

> **Design Philosophy**
> FinSight AI should feel like it belongs next to Revolut and Copilot Money on the App Store.
> Every screen must communicate *intelligence*, *trust*, and *financial clarity*.
> The AI is not a feature — it is the personality of the product.

---

# PART I — SCREEN-BY-SCREEN DESIGN

---

## SCREEN 0 — SPLASH SCREEN

### Purpose
Brand impression. Load Firebase auth state. Pre-warm ML engine.
This is the user's first 1.5 seconds with the product — it must earn trust instantly.

### Layout

```
┌─────────────────────────────────────┐
│                                     │
│                                     │
│                                     │
│                                     │
│           ●●●●●●●●●●               │  ← Animated particle field
│         ●           ●              │     (subtle, slow-moving dots
│        ●    ╔═══╗    ●             │      forming a gradient mesh)
│        ●    ║ ◈ ║    ●             │
│        ●    ╚═══╝    ●             │  ← App icon: rounded square
│         ●           ●              │     Deep Indigo fill
│           ●●●●●●●●●●               │     White "◈" glyph (AI spark)
│                                     │
│           FinSight AI               │  ← Display Large · White · Bold
│                                     │
│       Your Intelligent              │  ← Body Large · Neutral/400
│       Finance Coach                 │
│                                     │
│                                     │
│                                     │
│         ──────────────              │  ← Linear progress bar
│                                     │     Teal/500 on Neutral/900
│                                     │
│       Powered by Gemini AI  ◈       │  ← Label Small · Neutral/500
│                                     │
└─────────────────────────────────────┘
```

### Animations
- **0–300ms:** Logo scales from 0.6 → 1.0 with spring easing (stiffness 300, damping 28)
- **300–600ms:** "FinSight AI" text fades + slides up 12dp
- **600ms–1.5s:** Particle field animates continuously; progress bar fills left→right
- **1.5s:** Entire screen fades to black → routes to Auth or Dashboard

### Color Usage
- Background: `Neutral/950` (`#0A0D14`) — near-black, not pure black
- Icon container: `Indigo/600` gradient to `Violet/700`
- Progress bar: `Teal/400`
- "Powered by Gemini" chip: `Neutral/800` background, `Teal/400` icon

---

## SCREEN 1 — ONBOARDING (3-STEP FLOW)

### Purpose
Set user financial context before first use.
Collect: pocket money range, spending habits, financial goals.
This data seeds the AI model and pre-populates the dashboard.

### Step 1 of 3 — Financial Identity

```
┌─────────────────────────────────────┐
│                                     │
│  ○──────────●──────────○            │  ← Step indicator
│  1          2          3            │     Active: Indigo/500 dot
│                                     │     Inactive: Neutral/700 dot
│  ┌─────────────────────────────┐    │
│  │                             │    │
│  │   🎓  Welcome, Student      │    │  ← Illustration card
│  │                             │    │     Background: Indigo/900
│  │   Let's understand your     │    │     Rounded corners: 24dp
│  │   financial world first.    │    │
│  │                             │    │
│  └─────────────────────────────┘    │
│                                     │
│  My monthly pocket money is         │  ← Title Medium · TextPrimary
│  approximately:                     │
│                                     │
│  ┌──────────────┐ ┌──────────────┐  │
│  │  < RM 500    │ │  RM 500–800  │  │  ← Selection chips
│  └──────────────┘ └──────────────┘  │     Unselected: Neutral/800
│  ┌──────────────┐ ┌──────────────┐  │     Selected: Indigo/600 bg
│  │  RM 800–1200 │ │  RM 1200+    │  │     + Indigo/300 text
│  └──────────────┘ └──────────────┘  │     + checkmark icon
│                                     │
│  I tend to spend on: (pick all)     │  ← Body Medium · Neutral/400
│                                     │
│  🍔 Food   🚌 Transport  📚 Books   │  ← Icon + label chips
│  🎮 Games  ☕ Café       🛒 Shopping│
│                                     │
│  ┌───────────────────────────────┐  │
│  │         Continue  →           │  │  ← Primary Button
│  └───────────────────────────────┘  │
│                                     │
│        Skip for now                 │  ← Text link · Neutral/500
│                                     │
└─────────────────────────────────────┘
```

### Step 2 of 3 — Spending Behavior

```
┌─────────────────────────────────────┐
│                                     │
│  ●──────────●──────────○            │
│  1          2          3            │
│                                     │
│  How would you describe             │  ← Headline Small · White
│  your current money habits?         │
│                                     │
│  ┌─────────────────────────────┐    │
│  │  🟢  Budget Saver           │    │  ← Persona selection cards
│  │  I track every ringgit      │    │     Height: 72dp
│  │  and rarely overspend       │    │     Left accent bar: 4dp
│  └─────────────────────────────┘    │     Selected border: 2dp Indigo
│                                     │
│  ┌─────────────────────────────┐    │
│  │  🟡  Balanced Spender       │    │
│  │  I'm okay most months but   │    │
│  │  sometimes go overboard     │    │
│  └─────────────────────────────┘    │
│                                     │
│  ┌─────────────────────────────┐    │
│  │  🔴  Lifestyle Spender      │    │
│  │  I spend freely and         │    │
│  │  rarely save                │    │
│  └─────────────────────────────┘    │
│                                     │
│  Do you have an active exam week?   │  ← Body Medium
│  ┌──────────┐  ┌──────────────┐     │
│  │  🎓 Yes  │  │  ✗  No       │     │  ← Toggle chips
│  └──────────┘  └──────────────┘     │
│                                     │
│  ┌───────────────────────────────┐  │
│  │         Continue  →           │  │
│  └───────────────────────────────┘  │
│                                     │
└─────────────────────────────────────┘
```

### Step 3 of 3 — Financial Goals

```
┌─────────────────────────────────────┐
│                                     │
│  ●──────────●──────────●            │
│  1          2          3            │
│                                     │
│  What's your biggest               │  ← Headline Small
│  financial goal?                    │
│                                     │
│  ┌─────────────────────────────┐    │  ← Goal cards with icons
│  │  💻  Save for a Laptop      │    │     Selected: fills with
│  └─────────────────────────────┘    │     Indigo/800, white text
│  ┌─────────────────────────────┐    │     + check icon top-right
│  │  🏠  Save for Housing Deposit│   │
│  └─────────────────────────────┘    │
│  ┌─────────────────────────────┐    │
│  │  ✈️  Travel Fund            │    │
│  └─────────────────────────────┘    │
│  ┌─────────────────────────────┐    │
│  │  🚗  Vehicle Fund           │    │
│  └─────────────────────────────┘    │
│  ┌─────────────────────────────┐    │
│  │  📈  Build an Emergency Fund│    │
│  └─────────────────────────────┘    │
│                                     │
│  ┌───────────────────────────────┐  │
│  │   🚀  Set Up My FinSight AI  │  │  ← Primary CTA
│  └───────────────────────────────┘  │
│                                     │
└─────────────────────────────────────┘
```

### Loading State (after Step 3 submit)

```
┌─────────────────────────────────────┐
│                                     │
│         ◈ FinSight AI              │
│                                     │
│    Setting up your financial        │
│    intelligence profile...          │
│                                     │
│   ✓  Calibrating AI model          │  ← Steps appear one by one
│   ✓  Loading spending history       │     with 300ms delay each
│   ✓  Analyzing your patterns        │     ✓ = Teal/400 checkmark
│   ⟳  Preparing your dashboard...   │     ⟳ = spinning indicator
│                                     │
└─────────────────────────────────────┘
```

---

## SCREEN 2 — AUTHENTICATION

### Purpose
Login / Register. Must feel secure and trustworthy, not like a class assignment form.
Inspired by Revolut's clean, minimal auth flow.

### Login State

```
┌─────────────────────────────────────┐
│                                     │
│                                     │
│   ◈                                 │  ← Small logo mark (24dp)
│                                     │
│   Welcome back                      │  ← Display Small · White · Bold
│   Sign in to FinSight AI            │  ← Body Large · Neutral/400
│                                     │
│                                     │
│   ┌───────────────────────────────┐ │  ← Email field
│   │ ✉  Email address             │ │     Background: Neutral/900
│   │                              │ │     Border: 1dp Neutral/700
│   └───────────────────────────────┘ │     On focus: 2dp Indigo/500
│                                     │     Label floats up (M3 style)
│   ┌───────────────────────────────┐ │
│   │ 🔒  Password               👁 │ │  ← Password field
│   │                              │ │     Eye icon toggles visibility
│   └───────────────────────────────┘ │
│                                     │
│                   Forgot password?  │  ← Text button · Indigo/400
│                                     │
│   ┌───────────────────────────────┐ │
│   │         Sign In               │ │  ← Primary button
│   └───────────────────────────────┘ │     Full width · 56dp height
│                                     │
│   ────────────  or  ────────────    │  ← Divider with label
│                                     │
│   ┌───────────────────────────────┐ │
│   │  G  Continue with Google      │ │  ← Google button (future)
│   └───────────────────────────────┘ │     Neutral/800 bg, white text
│                                     │
│                                     │
│  Don't have an account?  Register   │  ← Footer · Body Medium
│                           ↑         │     "Register" = Indigo/400
│                                     │
└─────────────────────────────────────┘
```

### Register State (expanded)

```
┌─────────────────────────────────────┐
│  ←                                  │  ← Back button
│                                     │
│   Create your account               │  ← Display Small
│   Start your financial journey      │  ← Body Large · Neutral/400
│                                     │
│   ┌───────────────────────────────┐ │
│   │ 👤  Full name                 │ │
│   └───────────────────────────────┘ │
│   ┌───────────────────────────────┐ │
│   │ ✉  University email address  │ │
│   └───────────────────────────────┘ │
│   ┌───────────────────────────────┐ │
│   │ 🔒  Create password         👁│ │
│   └───────────────────────────────┘ │
│                                     │
│   ████░░░░  Password strength       │  ← Strength bar (animated)
│   Needs uppercase + number          │  ← Hint text · Body Small
│                                     │
│   ☐  I agree to the Terms of       │  ← Checkbox + text
│      Service and Privacy Policy     │
│                                     │
│   ┌───────────────────────────────┐ │
│   │       Create Account          │ │
│   └───────────────────────────────┘ │
│                                     │
└─────────────────────────────────────┘
```

### Error State

```
│   ┌───────────────────────────────┐ │
│   │ ✉  wrong@email.com           │ │  ← Field border: Red/500
│   └───────────────────────────────┘ │
│   ⚠  No account found with          │  ← Error text · Red/400
│      this email address.            │     Appears with slide-in
│                                     │     animation from below
```

---

## SCREEN 3 — DASHBOARD (HOME)

### Purpose
The command center. The user should immediately understand:
1. Their current financial health at a glance
2. Their AI coach's assessment of their spending
3. Recent activity
4. Quick actions

This is the most important screen — it must look like a real fintech app.

### Full Layout

```
┌─────────────────────────────────────┐
│ ◈  FinSight AI          🔔  [👤]   │  ← Top app bar
│                          (3)        │     "◈" = brand mark
│                          badge      │     "🔔(3)" = notification bell
│                                     │     "[👤]" = avatar circle
│                                     │
│ ┌─────────────────────────────────┐ │
│ │  Good morning, Ahmad 👋         │ │  ← Greeting card
│ │  Thursday, 26 Jun 2026          │ │     Background: Indigo/900
│ │                                 │ │     Rounded: 20dp
│ │  ┌───────────────────────────┐  │ │
│ │  │    TOTAL WALLET BALANCE   │  │ │  ← Balance section
│ │  │                           │  │ │
│ │  │      RM 1,247.50          │  │ │  ← Display Large · White
│ │  │                           │  │ │     Number animates count-up
│ │  │  ↑ +RM 200  Income today  │  │ │  ← Change indicator
│ │  └───────────────────────────┘  │ │     Green/400 arrow + text
│ │                                 │ │
│ │  ┌─────────────┐ ┌───────────┐  │ │
│ │  │  ↓ Spent    │ │ ↑ Saved   │  │ │  ← Mini stat pills
│ │  │  RM 580.20  │ │ RM 120.00 │  │ │     Pill bg: Neutral/800
│ │  │  This month │ │ This month│  │ │     at 60% opacity
│ │  └─────────────┘ └───────────┘  │ │
│ └─────────────────────────────────┘ │
│                                     │
│  Quick Actions                      │  ← Section label · Label Large
│                                     │
│  ┌──────┐ ┌──────┐ ┌──────┐ ┌────┐ │
│  │  ↓   │ │  ↑   │ │  📊  │ │ ⋯ │ │  ← Quick action pills
│  │ Add  │ │Income│ │ Stats│ │More│ │     Size: 72×72dp square
│  │Expense│ │      │ │      │ │    │ │     Background: Neutral/800
│  └──────┘ └──────┘ └──────┘ └────┘ │     Icon: 24dp · Indigo/400
│                                     │     Label: Label Small
│                                     │
│  ┌─────────────────────────────────┐ │
│  │  🤖  AI Coach Insight           │ │  ← AI insight card
│  │                                 │ │     Background: subtle gradient
│  │  Your spending this week is     │ │     Indigo/900 → Violet/900
│  │  14% lower than last week.      │ │     Left border: 4dp Teal/400
│  │  You're on track for your       │ │     "AI Coach" label: Teal/400
│  │  laptop savings goal! 🎯        │ │
│  │                                 │ │
│  │  Spending Class:  ● Moderate    │ │  ← RF model result badge
│  │  Persona:  ⬟ Balanced Spender  │ │  ← KMeans result badge
│  │                                 │ │
│  │  [ View Full Analysis → ]       │ │  ← Teal text button
│  └─────────────────────────────────┘ │
│                                     │
│  Budget Health          See all →   │  ← Section header
│                                     │
│  ┌─────────────────────────────────┐ │
│  │  🍔 Food          RM 284/400    │ │  ← Budget progress row
│  │  ████████░░░░  71%              │ │     Bar: 4dp height
│  └─────────────────────────────────┘ │     Green < 60%, Yellow 60-85%
│  ┌─────────────────────────────────┐ │     Red > 85%
│  │  🚌 Transport     RM 95/120     │ │
│  │  ████████████░  79%             │ │
│  └─────────────────────────────────┘ │
│  ┌─────────────────────────────────┐ │
│  │  🎮 Entertainment RM 130/100 ⚠  │ │  ← Over-budget state
│  │  ████████████████  130% ↑       │ │     Bar: Red/500
│  └─────────────────────────────────┘ │     Warning icon: Amber/400
│                                     │
│  Recent Transactions    See all →   │  ← Section header
│                                     │
│  ┌─────────────────────────────────┐ │
│  │  🍜  Lunch at Canteen   -RM8.50 │ │  ← Transaction row
│  │      Food · Today 12:34pm       │ │     Amount: Red text (expense)
│  └─────────────────────────────────┘ │     Category icon + name
│  ┌─────────────────────────────────┐ │     Subtitle: category · time
│  │  🎓  PTptn Allowance  +RM200.00 │ │  ← Income row
│  │      Income · Today 09:00am     │ │     Amount: Teal/400 (income)
│  └─────────────────────────────────┘ │
│  ┌─────────────────────────────────┐ │
│  │  🚌  RapidKL Bus        -RM2.00 │ │
│  │      Transport · Yesterday      │ │
│  └─────────────────────────────────┘ │
│                                     │
│  ┌──────┬──────┬──────┬──────┬────┐ │  ← Bottom navigation
│  │  🏠  │  💳  │  📊  │  🤖  │ 👤│ │     5 tabs
│  │ Home │Wallet│Stats │Coach │Prof│ │
│  └──────┴──────┴──────┴──────┴────┘ │
└─────────────────────────────────────┘
```

### Loading State (Skeleton)
```
│  ┌─────────────────────────────────┐ │
│  │  ████████████████████           │ │  ← Shimmer blocks
│  │  ████████████                   │ │     Neutral/800 base
│  │  ██████████████████████████     │ │     Animated shimmer: 1.5s loop
│  └─────────────────────────────────┘ │
│  ┌──────┐ ┌──────┐ ┌──────┐ ┌────┐  │  ← Skeleton quick actions
│  │██████│ │██████│ │██████│ │████│  │
│  └──────┘ └──────┘ └──────┘ └────┘  │
```

### Empty State (New User, No Transactions)
```
│  ┌─────────────────────────────────┐ │
│  │                                 │ │
│  │         💳                      │ │  ← Empty state illustration
│  │                                 │ │     Icon: 80dp · Neutral/600
│  │   No transactions yet           │ │  ← Title Medium · Neutral/300
│  │   Add your first expense        │ │  ← Body Medium · Neutral/500
│  │   to start tracking             │ │
│  │                                 │ │
│  │  [ + Add First Transaction ]    │ │  ← Outlined button
│  └─────────────────────────────────┘ │
```

### Dashboard — Floating Action Button (FAB)
```
                        ┌──────────────┐
                        │  +  Add New  │  ← Extended FAB
                        └──────────────┘  Indigo/500 · shadow-lg
                                          Appears after scroll-up
                                          Collapses to circle on scroll-down
```

### Dashboard Animations
- **Balance counter:** Counts up from 0 to actual value over 800ms with ease-out
- **Budget bars:** Fill from left to right over 600ms with stagger 100ms each
- **AI card:** Slides up from below with fade, 400ms delay after balance appears
- **Transaction rows:** Staggered fade-in, 60ms between each row

---

## SCREEN 4 — ADD TRANSACTION (Bottom Sheet)

### Purpose
Fast expense/income logging. Must be quick — users log while still at the food stall.

```
┌─────────────────────────────────────┐
│                                     │
│                                     │
│   ─────────────                     │  ← Drag handle
│                                     │
│  Add Transaction                    │  ← Title Large · White
│                                     │
│  ┌──────────────┬──────────────┐    │
│  │   Expense    │    Income    │    │  ← Segmented control
│  └──────────────┴──────────────┘    │     Selected tab: Indigo/600
│                                     │     Deselected: Neutral/800
│                                     │
│   RM  ___________                   │  ← Amount input
│       0.00                          │     Display Large · White
│                                     │     Cursor blinking · Indigo/400
│  ┌─────────────────────────────┐    │  ← Big number keyboard
│  │  1   2   3                  │    │     Native number pad appears
│  │  4   5   6                  │    │
│  │  7   8   9                  │    │
│  │  .   0   ⌫                  │    │
│  └─────────────────────────────┘    │
│                                     │
│  Category:                          │
│                                     │
│  ┌────┐ ┌────┐ ┌────┐ ┌────┐ ┌───┐ │  ← Category chips (scrollable)
│  │ 🍔 │ │ 🚌 │ │ 📚 │ │ 🎮 │ │ + │ │     Selected: Indigo bg
│  │Food│ │Tpt │ │Edu │ │Ent │ │   │ │     Size: 64×64dp
│  └────┘ └────┘ └────┘ └────┘ └───┘ │
│                                     │
│  ┌───────────────────────────────┐  │
│  │  📝  Description (optional)  │  │  ← Text field
│  └───────────────────────────────┘  │
│                                     │
│  ┌───────────────────────────────┐  │
│  │  📅  Today, Thu 26 Jun       │  │  ← Date picker trigger
│  └───────────────────────────────┘  │
│                                     │
│  ┌───────────────────────────────┐  │
│  │         Save Transaction      │  │  ← Primary button
│  └───────────────────────────────┘  │
│                                     │
└─────────────────────────────────────┘
```

### Success State (after save)
```
│  ┌─────────────────────────────────┐ │
│  │                                 │ │
│  │     ✓                           │ │  ← Checkmark animates in
│  │                                 │ │     Circle scales from 0.5→1.0
│  │  Transaction saved!             │ │     Color: Teal/400
│  │  RM 8.50 · Food                 │ │
│  └─────────────────────────────────┘ │  ← Sheet auto-dismisses 1.2s later
```

---

## SCREEN 5 — TRANSACTIONS

### Purpose
Full transaction history. Browse, search, filter, and manage spending records.
Should look like a polished bank statement app.

```
┌─────────────────────────────────────┐
│  ←  Transactions         ⋯          │  ← Top bar · "⋯" = export menu
│                                     │
│  ┌───────────────────────────────┐  │
│  │ 🔍  Search transactions...   │  │  ← Search bar · Neutral/800
│  └───────────────────────────────┘  │     Full width · 48dp height
│                                     │
│  ┌──┐ ┌───────┐ ┌────────┐ ┌──────┐│  ← Filter chips (scrollable)
│  │All│ │Expense│ │ Income │ │ Food ││     Tappable filter pills
│  └──┘ └───────┘ └────────┘ └──────┘│     Active: Indigo/600
│                                     │
│  ┌─────────────────────────────────┐│  ← Month summary banner
│  │  June 2026                      ││     Subtle Neutral/800 bg
│  │  Spent: RM 580.20               ││
│  │  Income: RM 1,200.00            ││     Teal → Red gradient text
│  │  Net: +RM 619.80                ││
│  └─────────────────────────────────┘│
│                                     │
│  TODAY                              │  ← Section header · Label Medium
│                            Neutral/500
│  ┌─────────────────────────────────┐│
│  │  ┌──┐  Lunch at Canteen         ││  ← Transaction card
│  │  │🍔│  Food · Breakfast         ││     Icon: 40dp circle
│  │  └──┘  12:34pm                  ││     Category color fill
│  │                      -RM 8.50   ││     Amount: right-aligned
│  └─────────────────────────────────┘│     Red = expense
│  ┌─────────────────────────────────┐│     Teal = income
│  │  ┌──┐  PTptn Allowance          ││
│  │  │🎓│  Income                   ││
│  │  └──┘  09:00am                  ││
│  │                     +RM 200.00  ││
│  └─────────────────────────────────┘│
│                                     │
│  YESTERDAY                          │  ← Section header
│                                     │
│  ┌─────────────────────────────────┐│
│  │  ┌──┐  RapidKL Bus             ││
│  │  │🚌│  Transport               ││
│  │  └──┘  08:15am                  ││
│  │                      -RM 2.00   ││
│  └─────────────────────────────────┘│
│                                     │
│  ┌─────────────────────────────────┐│
│  │  ┌──┐  Grab Coffee             ││
│  │  │☕│  Food                    ││
│  │  └──┘  10:20am                  ││
│  │                      -RM 9.00   ││
│  └─────────────────────────────────┘│
│                                     │
│  ┌──────┬──────┬──────┬──────┬────┐ │
│  │  🏠  │  💳  │  📊  │  🤖  │ 👤│ │
│  │ Home │Wallet│Stats │Coach │Prof│ │
│  └──────┴──────┴──────┴──────┴────┘ │
└─────────────────────────────────────┘
```

### Transaction Detail (after tap — expands in-place or bottom sheet)

```
┌─────────────────────────────────────┐
│  ─────────────                      │  ← Drag handle
│                                     │
│  ┌──────────────────────────────┐   │
│  │   ┌────────────────────┐    │   │  ← Large category icon
│  │   │         🍔         │    │   │     80dp circle · Food/orange
│  │   └────────────────────┘    │   │
│  │                              │   │
│  │   Lunch at Canteen           │   │  ← Title Large
│  │   Food · Breakfast           │   │  ← Body Medium · Neutral/400
│  │                              │   │
│  │   RM 8.50                    │   │  ← Display Medium · Red/400
│  │   26 Jun 2026 · 12:34pm     │   │  ← Body Medium · Neutral/400
│  └──────────────────────────────┘   │
│                                     │
│  Notes:                             │
│  ──────────────────────────         │
│  Nasi lemak + milo ais              │  ← User notes (if any)
│                                     │
│  AI Tag: 🍔 Dining Out             │  ← Auto-categorized label
│                                     │
│  ┌──────────────┐ ┌──────────────┐  │
│  │  ✏ Edit     │ │  🗑 Delete   │  │  ← Action buttons
│  └──────────────┘ └──────────────┘  │
│                                     │
└─────────────────────────────────────┘
```

### Delete Confirmation Dialog

```
│  ┌─────────────────────────────────┐ │
│  │                                 │ │
│  │  Delete Transaction?            │ │  ← Title · White
│  │                                 │ │
│  │  This will permanently remove   │ │  ← Body · Neutral/400
│  │  "Lunch at Canteen · RM 8.50"  │ │
│  │  from your records.             │ │
│  │                                 │ │
│  │   [ Cancel ]    [ Delete ]      │ │  ← Cancel: text · Delete: Red
│  └─────────────────────────────────┘ │
```

---

## SCREEN 6 — ANALYTICS

### Purpose
Deep financial intelligence. Charts that tell a story, not just display numbers.
Inspired by Copilot Money and Monarch Money's analytics approach.

```
┌─────────────────────────────────────┐
│  ←  Analytics            Jun 2026 ▼ │  ← Month picker dropdown
│                                     │
│  ┌──────────────┬──────────────┐    │  ← Period selector
│  │   Weekly     │   Monthly    │    │     Tab style
│  └──────────────┴──────────────┘    │
│                                     │
│  ┌─────────────────────────────────┐│
│  │  SPENDING OVERVIEW               ││  ← Gradient card
│  │                                  ││     Background: Neutral/900
│  │         RM 580.20               ││  ← Center total
│  │         Total Spent              ││     Display Medium · White
│  │                                  ││
│  │  ┌──────────────────────────┐   ││  ← Donut chart
│  │  │        ████              │   ││     48dp inner radius
│  │  │      ██    ██            │   ││     8dp ring width
│  │  │     ██  ◉   ██           │   ││     Segment colors:
│  │  │      ██    ██            │   ││     Food=Orange, Tpt=Blue
│  │  │        ████              │   ││     Edu=Purple, Ent=Teal
│  │  └──────────────────────────┘   ││     Others=Neutral
│  │                                  ││
│  │  ● Food    48%   RM 284.20      ││  ← Legend rows
│  │  ● Tpt     16%   RM 95.00       ││     Dot = category color
│  │  ● Edu     19%   RM 108.50      ││     Amount right-aligned
│  │  ● Ent     12%   RM 67.50       ││
│  │  ● Other    5%   RM 25.00       ││
│  └─────────────────────────────────┘│
│                                     │
│  SPENDING TREND                     │  ← Section label
│                                     │
│  ┌─────────────────────────────────┐│
│  │                        RM 580   ││  ← Line chart card
│  │  RM ▲                           ││     X-axis: days of month
│  │  600│      ╭─╮                  ││     Y-axis: amount
│  │  400│  ╭─╮ │ ╰─╮               ││     Gradient fill below line:
│  │  200│ ╭╯ ╰─╯   ╰──             ││     Indigo/500 → transparent
│  │    0└────────────────────────── ││     Smooth bezier curves
│  │     1  5  10  15  20  25  30    ││     Touch shows tooltip
│  │     Mon          Fri            ││
│  └─────────────────────────────────┘│
│                                     │
│  DAILY AVERAGE                      │
│                                     │
│  ┌─────────────────────────────────┐│
│  │  RM ▲                           ││  ← Bar chart
│  │  60 │  ▄  ▄       ▄             ││     Bars: Indigo/500
│  │  40 │ ██ ██   ▄  ██             ││     Highlighted bar: Teal/400
│  │  20 │███████ ██ ████            ││     (current day)
│  │   0 └────────────────────────── ││
│  │    Mon Tue Wed Thu Fri Sat Sun  ││
│  └─────────────────────────────────┘│
│                                     │
│  AI SPENDING FORECAST               │  ← MLP prediction section
│                                     │
│  ┌─────────────────────────────────┐│
│  │  🤖                             ││  ← Forecast card
│  │  Based on your patterns,        ││     Background: Indigo/900
│  │  we predict your spending       ││     Left border: Teal/400
│  │  next week will be:             ││
│  │                                 ││
│  │       RM 142.80 – RM 165.00    ││  ← Predicted range
│  │                                 ││     Body Large · Teal/300
│  │  ↓ 8% lower than this week     ││  ← Trend indicator
│  └─────────────────────────────────┘│
│                                     │
│  ┌──────┬──────┬──────┬──────┬────┐ │
│  │  🏠  │  💳  │  📊  │  🤖  │ 👤│ │
│  └──────┴──────┴──────┴──────┴────┘ │
└─────────────────────────────────────┘
```

### Chart Tooltip (on touch)

```
│          ╔══════════════╗           │
│          ║  Wed, 18 Jun ║           │  ← Floating tooltip
│          ║  RM 45.20    ║           │     Background: Neutral/100 (light)
│          ║  3 transactions║          │     Shadow: elevation-4
│          ╚══════╤═══════╝           │     Tail points to chart
│                 │                   │
```

---

## SCREEN 7 — AI HUB

### Purpose
The "intelligence center." This is FinSight AI's flagship screen.
Users see their AI-computed financial persona, risk analysis, and can enter the AI Chat.
This must feel like Copilot Money's "AI Insights" meets Google's Gemini interface.

```
┌─────────────────────────────────────┐
│  AI Financial Coach         ◈       │  ← Header · "◈" = Gemini mark
│                                     │
│  ┌─────────────────────────────────┐│
│  │                                 ││  ← Persona hero card
│  │  YOUR FINANCIAL PERSONA         ││     Full-width · 160dp height
│  │                                 ││     Background: gradient mesh
│  │   ⬟  Balanced Spender          ││     Indigo/900 → Violet/900
│  │                                 ││     "⬟" = hexagon icon
│  │  You manage your money well.    ││     · 56dp · White
│  │  Keep monitoring entertainment  ││
│  │  spending to stay on track.     ││
│  │                                 ││  ← Generated by KMeans model
│  │  Confidence: ████████░░  80%   ││  ← Confidence bar
│  └─────────────────────────────────┘│
│                                     │
│  AI HEALTH SCORE                    │  ← Section label
│                                     │
│  ┌─────────────────────────────────┐│
│  │    ┌──────────────────────┐     ││
│  │    │                      │     ││
│  │    │      85 / 100        │     ││  ← Arc gauge
│  │    │    ████████████░░░   │     ││     Arc: 240° sweep
│  │    │       GOOD           │     ││     Color: Green/400 at 85
│  │    └──────────────────────┘     ││     Score text: Display Large
│  │                                  ││
│  │  What affects your score:        ││
│  │  ✓ Within budget on 4/6 cats    ││  ← Score breakdown
│  │  ✓ Positive savings this month  ││     ✓ = Teal/400
│  │  ⚠ Entertainment over budget   ││     ⚠ = Amber/400
│  │  ⚠ Low emergency fund balance  ││
│  └─────────────────────────────────┘│
│                                     │
│  SPENDING CLASSIFICATION            │  ← RF model result
│                                     │
│  ┌─────────────────────────────────┐│
│  │   ● Low ────── ● Moderate ─── ○ High  ││  ← 3-stage slider visual
│  │              ↑ YOU                ││     Pointer at "Moderate"
│  │                                  ││
│  │  Your spending class this month: ││
│  │  MODERATE SPENDING               ││  ← Label Large · Yellow/400
│  │                                  ││
│  │  "Your expenses are balanced,    ││  ← RF advice string
│  │   but watch your entertainment." ││
│  └─────────────────────────────────┘│
│                                     │
│  AI RECOMMENDATIONS                 │
│                                     │
│  ┌─────────────────────────────────┐│
│  │  💡  Reduce food delivery by    ││  ← Recommendation cards
│  │      RM 30 to hit savings goal  ││     3dp left accent · Teal/400
│  └─────────────────────────────────┘│
│  ┌─────────────────────────────────┐│
│  │  💡  Your bus usage spike Fri-  ││
│  │      Sat adds RM 12 extra/week  ││
│  └─────────────────────────────────┘│
│                                     │
│  ┌─────────────────────────────────┐│  ← Chat entry card
│  │  ◈  Chat with your AI Coach    ││     Full-width · 64dp
│  │  Ask anything about your money  ││     Background: Indigo/800
│  │                         →       ││     Teal right arrow
│  └─────────────────────────────────┘│
│                                     │
│  ┌──────┬──────┬──────┬──────┬────┐ │
│  │  🏠  │  💳  │  📊  │  🤖  │ 👤│ │
│  └──────┴──────┴──────┴──────┴────┘ │
└─────────────────────────────────────┘
```

---

## SCREEN 8 — AI CHAT

### Purpose
Conversational AI interface powered by Gemini.
Users ask natural language questions: "How much did I spend on food last week?"
Must feel like Gemini's UI — clean, spacious, and premium.

```
┌─────────────────────────────────────┐
│  ←  AI Coach                  ◈     │  ← Header · "◈" = Gemini glyph
│                                     │     Tap ◈ = model info modal
│  ┌─────────────────────────────────┐│  ← Context chip bar
│  │ 📊 Based on Jun 2026 data       ││     Neutral/800 · scrollable
│  └─────────────────────────────────┘│
│                                     │
│                ┌──────────────────┐ │  ← AI greeting bubble
│                │  ◈               │ │     Right-aligned system bubble
│                │  Hi Ahmad! I'm   │ │     Background: Indigo/800
│                │  your FinSight   │ │     Corner: 20dp
│                │  AI Coach. Ask   │ │     Tail: bottom-right
│                │  me anything     │ │
│                │  about your      │ │
│                │  finances. 💙    │ │
│                └──────────────────┘ │
│                                     │
│ ┌──────────────────┐                │  ← User bubble
│ │ How much did I   │                │     Left-aligned
│ │ spend on food    │                │     Background: Neutral/700
│ │ last week?       │                │     Corner: 20dp
│ └──────────────────┘                │
│  12:34pm                            │  ← Timestamp · Label Small
│                                     │
│                ┌──────────────────┐ │  ← AI response bubble
│                │  ◈               │ │
│                │  Last week you   │ │
│                │  spent RM 89.50  │ │
│                │  on food across  │ │
│                │  11 transactions. │ │
│                │                  │ │
│                │  ┌────────────┐  │ │  ← Inline mini chart in bubble
│                │  │  Food Spend│  │ │     168×80dp bar chart
│                │  │  Mon ████  │  │ │
│                │  │  Tue ██    │  │ │
│                │  │  Wed █████ │  │ │
│                │  └────────────┘  │ │
│                │                  │ │
│                │  That's 15% more │ │
│                │  than the week   │ │
│                │  before. 🍔      │ │
│                └──────────────────┘ │
│                                     │
│  ┌─────────────────────────────────┐│  ← Quick reply chips
│  │ 📊 Show breakdown  │ 💡 Tips    ││     Suggestion buttons
│  └─────────────────────────────────┘│
│                                     │
│  ┌─────────────────────────────────┐│  ← Input bar (sticky bottom)
│  │ ◈  Ask your AI coach...    [→] ││     Background: Neutral/900
│  └─────────────────────────────────┘│     Send button: Indigo/500
│                                     │
└─────────────────────────────────────┘
```

### Typing Indicator State

```
│                ┌──────────────────┐ │
│                │  ◈  ●●●          │ │  ← Pulsing dots
│                └──────────────────┘ │     3 dots scale 0.6→1.0
│                                     │     150ms stagger between dots
```

### Empty/First Chat State

```
│                                     │
│                                     │
│         ◈                           │  ← Large Gemini icon · 64dp
│                                     │
│   What would you like to know       │  ← Headline Small
│   about your finances?              │
│                                     │
│  ┌─────────────────────────────────┐│  ← Suggestion chips (grid)
│  │ 📊 How much did I spend on food ││
│  │    this month?                  ││
│  └─────────────────────────────────┘│
│  ┌─────────────────────────────────┐│
│  │ 💰 Am I on track for my         ││
│  │    savings goal?                ││
│  └─────────────────────────────────┘│
│  ┌─────────────────────────────────┐│
│  │ 📅 What's my biggest expense    ││
│  │    category this week?          ││
│  └─────────────────────────────────┘│
│                                     │
```

---

## SCREEN 9 — BUDGET PLANNER

### Purpose
Set, manage, and monitor spending budgets by category.
Should feel like a professional budgeting tool, not a student form.

```
┌─────────────────────────────────────┐
│  ←  Budget Planner       + Add      │  ← Header · + Add opens sheet
│                                     │
│  JUNE 2026 OVERVIEW                 │
│                                     │
│  ┌─────────────────────────────────┐│  ← Summary card
│  │  Total Budget   RM 1,000.00     ││     Background: Neutral/900
│  │  Total Spent    RM 580.20       ││
│  │  Remaining      RM 419.80  ✓    ││  ← Green tick (under budget)
│  │                                  ││
│  │  ████████████████░░░░░░  58%    ││  ← Overall budget bar
│  └─────────────────────────────────┘│
│                                     │
│  CATEGORY BUDGETS                   │  ← Section label
│                                     │
│  ┌─────────────────────────────────┐│  ← Budget card (Food)
│  │  🍔  Food                       ││     Tap to edit limit
│  │  RM 284.20 of RM 400.00         ││     Swipe left to delete
│  │  ████████████░░░░░  71%   ✓    ││     Progress bar · Green
│  │  RM 115.80 remaining            ││
│  └─────────────────────────────────┘│
│  ┌─────────────────────────────────┐│
│  │  🚌  Transport                  ││
│  │  RM 95.00 of RM 120.00          ││
│  │  ████████████████░  79%  ⚠     ││  ← Amber warning (>75%)
│  │  RM 25.00 remaining             ││
│  └─────────────────────────────────┘│
│  ┌─────────────────────────────────┐│
│  │  🎮  Entertainment              ││
│  │  RM 130.00 of RM 100.00         ││
│  │  ████████████████████  130% 🔴  ││  ← Red (over budget)
│  │  RM 30.00 over limit  ⚠        ││
│  └─────────────────────────────────┘│
│  ┌─────────────────────────────────┐│
│  │  📚  Education                  ││
│  │  RM 108.50 of RM 150.00         ││
│  │  ████████████░░░░░░  72%   ✓   ││
│  │  RM 41.50 remaining             ││
│  └─────────────────────────────────┘│
│                                     │
│  💡 AI Tip                          │  ← AI insight card
│  ┌─────────────────────────────────┐│     Teal left border
│  │  Entertainment is your biggest  ││
│  │  overspend area. Try limiting   ││
│  │  streaming to RM 15/month.      ││
│  └─────────────────────────────────┘│
│                                     │
│                  [+  Add Budget  ]  │  ← FAB · Indigo/500
│                                     │
└─────────────────────────────────────┘
```

### Edit Budget Sheet

```
┌─────────────────────────────────────┐
│  ─────────────                      │
│                                     │
│  Edit Food Budget                   │  ← Title Large
│                                     │
│  ┌──────────────────────────────┐   │
│  │  RM  ___________             │   │  ← Amount input
│  │      400.00                  │   │     Display Large
│  └──────────────────────────────┘   │
│                                     │
│  ┌──────┐ ┌──────┐ ┌──────┐ ┌────┐ │  ← Quick-set buttons
│  │RM200 │ │RM300 │ │RM400 │ │RM500│ │     Tappable suggestion chips
│  └──────┘ └──────┘ └──────┘ └────┘ │
│                                     │
│  ┌───────────────────────────────┐  │
│  │          Save Budget          │  │
│  └───────────────────────────────┘  │
│                                     │
└─────────────────────────────────────┘
```

---

## SCREEN 10 — SAVINGS GOALS

### Purpose
Track savings targets. Celebrate progress. Make saving feel rewarding.
Inspired by Wallet by BudgetBakers' goal feature.

```
┌─────────────────────────────────────┐
│  ←  Savings Goals        + Add      │
│                                     │
│  GOALS SUMMARY                      │
│                                     │
│  ┌─────────────────────────────────┐│  ← Summary stats
│  │  Active Goals: 3                ││
│  │  Total Saved: RM 560.00         ││
│  │  Total Target: RM 3,800.00      ││
│  └─────────────────────────────────┘│
│                                     │
│  ┌─────────────────────────────────┐│  ← Goal card — Laptop
│  │  💻  Save for Laptop            ││     Status pill top-right
│  │                       ON TRACK  ││     Teal pill
│  │  RM 800 of RM 2,000             ││
│  │                                  ││
│  │  ████████░░░░░░░░░░░░  40%     ││  ← Animated progress arc
│  │                                  ││     or horizontal bar
│  │  🎯  Target: 31 Dec 2026        ││
│  │  📅  RM 160/month needed        ││
│  │                                  ││
│  │  [ + Add Deposit ]              ││  ← Teal text button
│  └─────────────────────────────────┘│
│                                     │
│  ┌─────────────────────────────────┐│  ← Goal card — Emergency
│  │  🏦  Emergency Fund             ││
│  │                         AT RISK ││  ← Amber pill
│  │  RM 200 of RM 1,000             ││
│  │                                  ││
│  │  ████░░░░░░░░░░░░░░░░  20%     ││
│  │                                  ││
│  │  🎯  Target: 30 Jun 2026        ││
│  │  ⚠  Behind schedule by 4 weeks  ││  ← Amber warning text
│  │                                  ││
│  │  [ + Add Deposit ]              ││
│  └─────────────────────────────────┘│
│                                     │
│  ┌─────────────────────────────────┐│  ← Completed goal
│  │  ✅  Textbooks Fund             ││     Muted · Neutral/700 bg
│  │                      COMPLETED  ││     Green pill
│  │  RM 200 of RM 200    ██████████ ││
│  └─────────────────────────────────┘│
│                                     │
│                 [ + New Goal ]      │  ← FAB
│                                     │
└─────────────────────────────────────┘
```

### Goal Completion Celebration

```
┌─────────────────────────────────────┐
│                                     │
│        🎉🎉🎉🎉🎉🎉🎉              │  ← Confetti animation
│        🎊              🎊           │     (falls from top)
│                                     │
│          ✓ Goal Achieved!           │  ← Checkmark scales in
│                                     │     Teal/400 circle · 80dp
│      Laptop Fund Complete           │  ← Title Large
│          RM 2,000 saved!            │  ← Body Large · Teal/400
│                                     │
│      You reached your goal          │
│      2 months ahead of schedule!   │
│                                     │
│  ┌───────────────────────────────┐  │
│  │     Share Achievement  📤    │  │  ← Share button
│  └───────────────────────────────┘  │
│  ┌───────────────────────────────┐  │
│  │       Set Next Goal  →        │  │  ← Primary button
│  └───────────────────────────────┘  │
│                                     │
└─────────────────────────────────────┘
```

---

## SCREEN 11 — REPORTS

### Purpose
Generate, preview, and export financial reports.
Must feel like a professional accounting tool, not a school project.

```
┌─────────────────────────────────────┐
│  ←  Financial Reports               │
│                                     │
│  ┌──────────────┬──────────────┐    │  ← Report type tabs
│  │   Monthly    │    Custom    │    │
│  └──────────────┴──────────────┘    │
│                                     │
│  Report Period:                     │
│  ┌─────────────────────────────┐    │  ← Date range picker
│  │  📅  Jun 1 → Jun 30, 2026  │    │     Neutral/800 bg · 48dp
│  └─────────────────────────────┘    │
│                                     │
│  REPORT PREVIEW                     │
│                                     │
│  ┌─────────────────────────────────┐│  ← Preview card
│  │  FinSight AI Financial Report   ││     Styled like a mini statement
│  │  Ahmad Fariz · June 2026        ││
│  │  ─────────────────────────────  ││
│  │                                  ││
│  │  Income          RM 1,200.00    ││
│  │  Total Expense     RM 580.20    ││
│  │  Net Savings       RM 619.80    ││
│  │  Savings Rate        51.6%      ││
│  │                                  ││
│  │  Top Categories:                 ││
│  │  1. Food         RM 284.20  49% ││
│  │  2. Education    RM 108.50  19% ││
│  │  3. Transport     RM 95.00  16% ││
│  │                                  ││
│  │  AI Assessment:                  ││
│  │  Balanced Spender · 85/100      ││
│  └─────────────────────────────────┘│
│                                     │
│  EXPORT OPTIONS                     │  ← Section label
│                                     │
│  ┌─────────────────────────────────┐│
│  │  📄  Export as PDF              ││  ← Export card
│  │      Professional formatted     ││     Tappable · full-width
│  │      report document            ││     Chevron right ›
│  │                               › ││
│  └─────────────────────────────────┘│
│  ┌─────────────────────────────────┐│
│  │  📊  Export as CSV              ││
│  │      Spreadsheet-compatible     ││
│  │      transaction data           ││
│  │                               › ││
│  └─────────────────────────────────┘│
│  ┌─────────────────────────────────┐│
│  │  📤  Share Report               ││
│  │      Send via WhatsApp,         ││
│  │      Email, or Drive            ││
│  │                               › ││
│  └─────────────────────────────────┘│
│                                     │
└─────────────────────────────────────┘
```

---

## SCREEN 12 — NOTIFICATIONS

### Purpose
Smart alerts, budget warnings, AI nudges, and goal milestones.
Each notification type has a distinct visual treatment.

```
┌─────────────────────────────────────┐
│  ←  Notifications       Clear All   │
│                                     │
│  ┌───────────────────────────────┐  │  ← Filter row
│  │ All │ Alerts │ Goals │ AI Tips│  │     Scrollable chips
│  └───────────────────────────────┘  │
│                                     │
│  TODAY                              │
│                                     │
│  ┌─────────────────────────────────┐│  ← Budget alert
│  │  ⚠  Budget Alert               ││     Left border: Red/500 · 4dp
│  │  Entertainment limit exceeded!  ││
│  │  RM 130 of RM 100 limit spent   ││
│  │  12 mins ago                    ││  ← Timestamp · Label Small
│  └─────────────────────────────────┘│
│                                     │
│  ┌─────────────────────────────────┐│  ← AI tip
│  │  🤖  AI Insight                 ││     Left border: Teal/400 · 4dp
│  │  Your food spending is 15%      ││
│  │  higher than your weekly avg.   ││
│  │  2 hours ago                    ││
│  └─────────────────────────────────┘│
│                                     │
│  YESTERDAY                          │
│                                     │
│  ┌─────────────────────────────────┐│  ← Goal update
│  │  🎯  Goal Progress              ││     Left border: Indigo/500
│  │  Laptop Fund: 40% complete!     ││
│  │  RM 800 of RM 2,000 reached     ││
│  │  Yesterday                      ││
│  └─────────────────────────────────┘│
│                                     │
│  ┌─────────────────────────────────┐│  ← Weekly summary
│  │  📊  Weekly Summary Ready       ││     Left border: Purple/400
│  │  Your week 3 report is ready    ││
│  │  to view in Analytics           ││
│  │  Yesterday                      ││
│  └─────────────────────────────────┘│
│                                     │
└─────────────────────────────────────┘
```

### Empty Notifications State

```
│                                     │
│            🔔                       │  ← Bell icon · 64dp
│                                     │
│    All quiet here                   │  ← Headline Small
│    No notifications yet             │  ← Body · Neutral/500
│                                     │
│    We'll notify you about budget    │
│    alerts and AI insights           │
│                                     │
```

---

## SCREEN 13 — PROFILE

### Purpose
User identity, app preferences, data management.
Must feel polished and trustworthy — like a banking app's settings.

```
┌─────────────────────────────────────┐
│  Profile                            │  ← Header (no back button)
│                                     │
│  ┌─────────────────────────────────┐│  ← Profile hero card
│  │                                  ││     Indigo/900 bg
│  │     ┌────────────────────┐      ││
│  │     │                    │      ││
│  │     │        A           │      ││  ← Avatar circle · 72dp
│  │     │  (first letter)    │      ││     Indigo/600 fill
│  │     └────────────────────┘      ││
│  │                                  ││
│  │     Ahmad Fariz                  ││  ← Title Large · White
│  │     ahmad@utem.edu.my           ││  ← Body Medium · Neutral/400
│  │                                  ││
│  │     Balanced Spender  ·  Score 85││  ← Persona + health score
│  │                                  ││     Label chips · Neutral/700
│  └─────────────────────────────────┘│
│                                     │
│  ACCOUNT                            │  ← Section label · Label Medium
│                                     │
│  ┌─────────────────────────────────┐│  ← Settings row group
│  │  👤  Edit Profile             › ││     Each row: 56dp height
│  │  ─────────────────────────────  ││     Icon 24dp · Neutral/400
│  │  🔒  Change Password          › ││     Chevron right
│  │  ─────────────────────────────  ││
│  │  💰  Monthly Budget Goal      › ││
│  │  ─────────────────────────────  ││
│  │  📱  Pocket Money Setting     › ││
│  └─────────────────────────────────┘│
│                                     │
│  PREFERENCES                        │  ← Section label
│                                     │
│  ┌─────────────────────────────────┐│
│  │  🌙  Dark Mode                  ││  ← Toggle row
│  │                          ● ○   ││     Toggle: M3 Switch
│  │  ─────────────────────────────  ││     Active: Indigo/500
│  │  🔔  Notifications              ││
│  │                          ● ○   ││
│  └─────────────────────────────────┘│
│                                     │
│  DATA & PRIVACY                     │  ← Section label
│                                     │
│  ┌─────────────────────────────────┐│
│  │  📥  Export All Data          › ││
│  │  ─────────────────────────────  ││
│  │  🗑  Reset All Data           › ││  ← Destructive · Red/400 text
│  └─────────────────────────────────┘│
│                                     │
│  ┌─────────────────────────────────┐│  ← Logout button
│  │  🚪  Sign Out                   ││     Red/400 text
│  └─────────────────────────────────┘│
│                                     │
│        Version 1.0.0 · FinSight AI │  ← Footer · Label Small · Neutral/600
│                                     │
└─────────────────────────────────────┘
```

### Reset Confirmation Dialog

```
│  ┌─────────────────────────────────┐ │
│  │  🗑  Reset All Data?            │ │  ← Title · White
│  │                                 │ │
│  │  This will permanently delete   │ │  ← Body · Neutral/400
│  │  all transactions, budgets,     │ │
│  │  and savings goals. This        │ │
│  │  cannot be undone.              │ │
│  │                                 │ │
│  │  Type "DELETE" to confirm:      │ │
│  │  ┌───────────────────────────┐  │ │
│  │  │                           │  │ │  ← Confirmation input
│  │  └───────────────────────────┘  │ │
│  │                                 │ │
│  │   [ Cancel ]    [ Delete All ]  │ │  ← Delete: Red/600 button
│  └─────────────────────────────────┘ │
```

---

# PART II — DESIGN SYSTEM

---

## 1. COLOR PALETTE

### Brand Colors

```
PRIMARY PALETTE — INDIGO (Trust, Intelligence, Finance)
────────────────────────────────────────────────────────
  Indigo/950   #0D0F1F   ← App background (deepest)
  Indigo/900   #111630   ← Card backgrounds
  Indigo/800   #1A2050   ← Elevated surfaces
  Indigo/700   #2230A0   ← Hover states
  Indigo/600   #3B47C0   ← Secondary actions, selected states
  Indigo/500   #4F5FD8   ← PRIMARY brand color · CTAs · Active nav
  Indigo/400   #717EE8   ← Icons · Links
  Indigo/300   #9BA6F2   ← Disabled states
  Indigo/200   #C5CBF8   ← Subtle tints
  Indigo/100   #E8EBFD   ← Light mode surfaces (future)

SECONDARY PALETTE — TEAL (AI, Positive, Success)
────────────────────────────────────────────────────────
  Teal/900     #062B2D   ← Dark teal backgrounds
  Teal/700     #0D6B71   ← Teal cards
  Teal/500     #14B8C0   ← AI elements · Success
  Teal/400     #2DD4DB   ← AI icons · Positive amounts · Savings
  Teal/300     #6DE8EC   ← Highlights
  Teal/200     #A8F4F7   ← Light teal

ACCENT — VIOLET (Premium, Gradient partner)
────────────────────────────────────────────────────────
  Violet/900   #1A0D35
  Violet/700   #4A1FA8
  Violet/500   #7C3AED

NEUTRAL SCALE (UI chrome)
────────────────────────────────────────────────────────
  Neutral/950   #070810   ← Deepest black
  Neutral/900   #0F1117   ← Background
  Neutral/850   #141720   ← Status bar area
  Neutral/800   #1C2030   ← Cards (default)
  Neutral/700   #252A3C   ← Borders · Dividers
  Neutral/600   #343A52   ← Disabled bg
  Neutral/500   #5A6280   ← Placeholder text · Secondary text
  Neutral/400   #8890A8   ← Body text secondary
  Neutral/300   #B8BDD0   ← Subtext
  Neutral/200   #DDE0EC   ← Light borders
  Neutral/100   #F4F5FA   ← Light mode bg (future)

SEMANTIC COLORS
────────────────────────────────────────────────────────
  Success    Green/400   #4ADE80   ← Under budget · Income
  Warning    Amber/400   #FBBF24   ← Approaching limit
  Danger     Red/400     #F87171   ← Over budget · Errors · Expenses
  Info       Blue/400    #60A5FA   ← Informational

GRADIENT DEFINITIONS
────────────────────────────────────────────────────────
  Brand Gradient:    Indigo/600 → Violet/500   (135°)
  AI Gradient:       Indigo/900 → Violet/900   (135°) — subtle
  Success Gradient:  Teal/700 → Teal/500       (135°)
  Card Shimmer:      Neutral/800 → Neutral/700 → Neutral/800  (shimmer loop)
```

---

## 2. TYPOGRAPHY SCALE

Based on **Inter** (primary) + **JetBrains Mono** (numbers/amounts)

```
DISPLAY
─────────────────────────────────────────────────────────────
  Display Large    Inter · 57sp · Line 64 · Weight 700 · Tracking -0.25
  Display Medium   Inter · 45sp · Line 52 · Weight 700 · Tracking 0
  Display Small    Inter · 36sp · Line 44 · Weight 600 · Tracking 0

HEADLINE
─────────────────────────────────────────────────────────────
  Headline Large   Inter · 32sp · Line 40 · Weight 600 · Tracking 0
  Headline Medium  Inter · 28sp · Line 36 · Weight 600 · Tracking 0
  Headline Small   Inter · 24sp · Line 32 · Weight 600 · Tracking 0

TITLE
─────────────────────────────────────────────────────────────
  Title Large      Inter · 22sp · Line 28 · Weight 500 · Tracking 0
  Title Medium     Inter · 16sp · Line 24 · Weight 500 · Tracking 0.15
  Title Small      Inter · 14sp · Line 20 · Weight 500 · Tracking 0.1

BODY
─────────────────────────────────────────────────────────────
  Body Large       Inter · 16sp · Line 24 · Weight 400 · Tracking 0.5
  Body Medium      Inter · 14sp · Line 20 · Weight 400 · Tracking 0.25
  Body Small       Inter · 12sp · Line 16 · Weight 400 · Tracking 0.4

LABEL
─────────────────────────────────────────────────────────────
  Label Large      Inter · 14sp · Line 20 · Weight 500 · Tracking 0.1
  Label Medium     Inter · 12sp · Line 16 · Weight 500 · Tracking 0.5
  Label Small      Inter · 11sp · Line 16 · Weight 500 · Tracking 0.5

MONOSPACED (amounts, numbers, account codes)
─────────────────────────────────────────────────────────────
  Mono Large       JetBrains Mono · 28sp · Weight 700 · Tracking -0.5
  Mono Medium      JetBrains Mono · 20sp · Weight 600 · Tracking -0.25
  Mono Small       JetBrains Mono · 14sp · Weight 500 · Tracking 0

USAGE RULES
─────────────────────────────────────────────────────────────
  Balance amounts    → Mono Large/Medium · White/Teal
  Expense amounts    → Mono Small/Medium · Red/400
  Income amounts     → Mono Small/Medium · Teal/400
  Screen titles      → Headline Small or Title Large
  Section labels     → Label Large · Neutral/500 · ALL CAPS
  Card descriptions  → Body Medium · Neutral/400
```

---

## 3. ELEVATION SYSTEM

```
ELEVATION LEVELS (Dark Theme)
─────────────────────────────────────────────────────────────

  Level 0   (Background)
  ├── Surface: Neutral/950
  └── Use: App background, screen base

  Level 1   (Cards, default)
  ├── Surface: Neutral/900
  ├── Shadow: none (dark theme uses tone overlay)
  └── Use: Transaction rows, list items, info cards

  Level 2   (Elevated cards)
  ├── Surface: Neutral/800
  ├── Shadow: 0 4 8 0 Black/20%
  └── Use: Hero cards, summary cards, modals

  Level 3   (Floating)
  ├── Surface: Neutral/750 (Neutral/800 + 4% white)
  ├── Shadow: 0 8 16 0 Black/30%
  └── Use: Bottom sheets, navigation drawer, FAB

  Level 4   (Overlays)
  ├── Surface: Neutral/700
  ├── Shadow: 0 12 24 0 Black/40%
  └── Use: Dialogs, tooltips, dropdowns

  Level 5   (Highest)
  ├── Surface: Neutral/650 (Neutral/700 + 4% white)
  ├── Shadow: 0 16 32 0 Black/50%
  └── Use: Context menus, snackbars

NOTE: In dark theme, elevation is expressed through surface tone
      (lighter = higher), not drop shadows. Shadows used sparingly
      for floating elements only.
```

---

## 4. CORNER RADIUS

```
RADIUS SCALE
─────────────────────────────────────────────────────────────
  r-none    0dp     → Dividers, flat separators
  r-xs      4dp     → Micro chips, badges, tags
  r-sm      8dp     → Small buttons, input borders
  r-md      12dp    → Default buttons, small cards
  r-lg      16dp    → Standard cards, list containers
  r-xl      20dp    → Hero cards, modal containers
  r-2xl     24dp    → Bottom sheets top corners
  r-3xl     28dp    → Large feature cards
  r-full    9999dp  → Pills, avatar circles, FABs, chips

USAGE MAP
─────────────────────────────────────────────────────────────
  Buttons (primary)     → r-full   (pill shape, M3 style)
  Buttons (secondary)   → r-full
  Input fields          → r-sm (8dp)
  Transaction rows      → r-lg (16dp)
  Dashboard hero card   → r-xl (20dp)
  Bottom sheets         → r-2xl (24dp) top only
  Dialogs               → r-xl (20dp) all corners
  Category icon circles → r-full
  FAB                   → r-full or r-2xl (extended)
  Chips/pills           → r-full
  Chart containers      → r-lg (16dp)
  Avatar                → r-full
```

---

## 5. BUTTON STYLES

```
PRIMARY BUTTON
─────────────────────────────────────────────────────────────
  Height:       56dp
  Width:        Full-width or hug-content (min 120dp)
  Background:   Indigo/500
  Text:         White · Label Large · Weight 600
  Corner:       r-full (pill)
  Icon (opt.):  24dp · White · left of text · 8dp gap

  States:
    Default  → Indigo/500
    Hover    → Indigo/400 (web)
    Pressed  → Indigo/600 + ripple (White/20%)
    Disabled → Neutral/700 bg · Neutral/500 text
    Loading  → Indigo/500 + centered spinner (White)

SECONDARY BUTTON (Outlined)
─────────────────────────────────────────────────────────────
  Height:       56dp
  Background:   Transparent
  Border:       1.5dp · Indigo/500
  Text:         Indigo/400 · Label Large · Weight 600
  Corner:       r-full

TONAL BUTTON
─────────────────────────────────────────────────────────────
  Height:       56dp
  Background:   Indigo/900 (tinted surface)
  Text:         Indigo/300 · Label Large
  Corner:       r-full

TEXT BUTTON (Link-style)
─────────────────────────────────────────────────────────────
  Height:       40dp
  Background:   Transparent
  Text:         Indigo/400 or Teal/400 · Label Large
  No border, no shadow
  Underline on hover (web)

DESTRUCTIVE BUTTON
─────────────────────────────────────────────────────────────
  Height:       56dp
  Background:   Red/900 (dark)
  Text:         Red/400 · Label Large · Weight 600
  Corner:       r-full

FAB (Floating Action Button)
─────────────────────────────────────────────────────────────
  Standard FAB:
    Size: 56×56dp · r-full
    Background: Indigo/500
    Icon: 24dp · White
    Shadow: Elevation Level 3

  Extended FAB:
    Height: 56dp · hug-content width
    Background: Indigo/500
    Content: [Icon 24dp] [Label Large] with 16dp gap
    Padding: 16dp horizontal
    Corner: r-full
    Collapse animation on scroll-down (shrinks to FAB circle)

ICON BUTTON
─────────────────────────────────────────────────────────────
  Size: 48×48dp touch target · 24dp icon visual
  Background: Transparent (default) or Neutral/800 (filled)
  Icon: 24dp · Neutral/400 → Indigo/400 (active)
  Corner: r-full
```

---

## 6. INPUT FIELD STYLES

```
TEXT FIELD (M3 Outlined style, dark adaptation)
─────────────────────────────────────────────────────────────
  Height:       56dp
  Background:   Neutral/900
  Border:       1dp · Neutral/700 → 2dp Indigo/500 (focused)
  Corner:       r-sm (8dp)
  Label:        Floats above on focus (M3 behavior)
                Body Medium → Label Small on float
                Color: Neutral/500 → Indigo/400 (focused)
  Input text:   Body Large · White
  Prefix icon:  24dp · Neutral/500 · left · 16dp padding
  Suffix icon:  24dp · Neutral/500 · right · 16dp padding
  Padding:      16dp horizontal · 16dp vertical

  States:
    Idle       → Neutral/900 bg · Neutral/700 border
    Focused    → Neutral/900 bg · 2dp Indigo/500 border · label Indigo/400
    Filled     → Neutral/900 bg · Neutral/700 border · label floated
    Error      → Neutral/900 bg · 2dp Red/500 border
    Disabled   → Neutral/800 bg · Neutral/800 border · Neutral/600 text

ERROR STATE
─────────────────────────────────────────────────────────────
  Border:       2dp Red/500
  Helper text:  Red/400 · Body Small · slides in below field
  Icon:         ⚠ Red/400 · trailing

AMOUNT INPUT (Special)
─────────────────────────────────────────────────────────────
  Height:       80dp
  Background:   Neutral/900 or transparent
  Text:         JetBrains Mono · Display Medium · White
  Prefix:       "RM" · Mono Small · Neutral/400
  No border, just bottom line: 2dp Indigo/500
  Hint text:    "0.00" · Neutral/600 · Mono Medium
```

---

## 7. CARD STYLES

```
STANDARD CARD (Default)
─────────────────────────────────────────────────────────────
  Background:   Neutral/800
  Corner:       r-lg (16dp)
  Padding:      20dp all sides
  Shadow:       Elevation Level 1
  Border:       none (default)

  Variants:
    Outlined    → Neutral/800 bg + 1dp Neutral/700 border
    Tinted      → Indigo/900 bg (for AI/financial insight cards)
    Filled      → Neutral/700 bg (higher emphasis)

HERO CARD (Dashboard balance, persona)
─────────────────────────────────────────────────────────────
  Background:   Indigo/900 → Violet/900 gradient
  Corner:       r-xl (20dp)
  Padding:      24dp
  Shadow:       Elevation Level 2

TRANSACTION ROW CARD
─────────────────────────────────────────────────────────────
  Height:       72dp
  Background:   Neutral/900
  Corner:       r-lg (16dp)
  Padding:      16dp horizontal
  Content:
    Left:  40dp circle icon (category color)
    Middle: Title (14sp W500) + Subtitle (12sp Neutral/400)
    Right: Amount (Mono 16sp) + secondary info

  Swipe-to-delete:
    Swipe left → reveals red "Delete" action area
    Background: Red/900
    Icon: 🗑 White · 24dp
    Spring animation returns if not fully swiped

AI INSIGHT CARD
─────────────────────────────────────────────────────────────
  Background:   Indigo/900
  Left border:  4dp · Teal/400
  Corner:       r-lg (16dp)
  Header:       "◈ AI Coach" · Label Medium · Teal/400
  Body:         Body Medium · Neutral/300

BUDGET PROGRESS CARD
─────────────────────────────────────────────────────────────
  Background:   Neutral/800
  Corner:       r-lg (16dp)
  Padding:      16dp
  Progress bar: 4dp height · r-full
  Colors:
    < 60%: Green/400
    60-85%: Amber/400
    > 85%: Red/500
    100%+: Red/500 + pulsing glow animation

NOTIFICATION CARD
─────────────────────────────────────────────────────────────
  Background:   Neutral/900
  Corner:       r-lg (16dp)
  Left accent:  4dp tall, r-full · Color by type:
    budget  → Red/500
    goal    → Indigo/500
    ai      → Teal/400
    weekly  → Purple/400
  Unread:   Neutral/850 bg (slightly brighter)
  Read:     Neutral/900 bg (standard)
```

---

## 8. CHART STYLES

```
DONUT/PIE CHART
─────────────────────────────────────────────────────────────
  Outer radius:   100dp
  Inner radius:   68dp (ring width: 32dp)
  Gap between segments: 3dp (arc gap)
  Center text:    Category name (on touch) + Amount
  Animation:      Draws arc from 0° clockwise over 800ms (ease-out-cubic)
  Touch:          Tap segment → scale to 105% + show tooltip
  Legend:         Below chart · dot + name + % + amount

  Category Colors:
    Food        #FB923C  (Orange/400)
    Transport   #60A5FA  (Blue/400)
    Education   #A78BFA  (Violet/400)
    Entertainment #2DD4DB (Teal/400)
    Shopping    #F472B6  (Pink/400)
    Bills       #FBBF24  (Amber/400)
    Healthcare  #4ADE80  (Green/400)
    Others      #94A3B8  (Slate/400)

LINE CHART (Spending trend)
─────────────────────────────────────────────────────────────
  Line:         2dp · Indigo/400
  Smoothing:    Bezier curves (cubic)
  Fill:         Gradient below line: Indigo/400 at 30% → transparent
  Data points:  6dp circles · Indigo/400 fill · White 2dp stroke
  Active point: Scales to 10dp · Teal/400 fill
  Grid lines:   Horizontal only · 1dp · Neutral/700 · dashed
  Axis labels:  Label Small · Neutral/500
  Tooltip:      Elevation Level 4 card · appears on touch/hover

BAR CHART (Daily/Weekly spending)
─────────────────────────────────────────────────────────────
  Bar width:    Column width ÷ 2 (with 50% gap)
  Corner:       r-sm (8dp) top corners only
  Default:      Indigo/500
  Highlighted:  Teal/400 (current day/week)
  Over-budget:  Red/500
  Animation:    Grows from bottom up, 600ms ease-out-cubic, staggered

PROGRESS BAR (Budget & Goals)
─────────────────────────────────────────────────────────────
  Height:       8dp
  Background:   Neutral/700
  Fill:         r-full both ends
  Animation:    Fills from left over 500ms, ease-out
  Color logic:  See Card Styles > Budget Progress Card

ARC GAUGE (Health Score)
─────────────────────────────────────────────────────────────
  Arc:          240° sweep (start: 150°)
  Stroke width: 12dp
  Background:   Neutral/700
  Fill:         Gradient: Red/500 → Amber/400 → Green/400
  Center:       Score number (Display Medium) + Category label
  Animation:    Arc draws from 0 → score value, 1s ease-out
```

---

## 9. SPACING SYSTEM

```
BASE UNIT: 4dp (Material Design foundation)

SPACING SCALE
─────────────────────────────────────────────────────────────
  sp-0     0dp    ← None
  sp-1     4dp    ← Micro gaps (icon-to-label, inline)
  sp-2     8dp    ← Small gaps (chip padding, row padding)
  sp-3     12dp   ← List item inner padding
  sp-4     16dp   ← Standard component padding
  sp-5     20dp   ← Card padding (standard)
  sp-6     24dp   ← Section spacing, hero card padding
  sp-8     32dp   ← Screen section gaps
  sp-10    40dp   ← Large section breaks
  sp-12    48dp   ← Between major sections
  sp-16    64dp   ← Screen-level padding (top/bottom)

SCREEN MARGINS
─────────────────────────────────────────────────────────────
  Horizontal margin:  16dp (left/right screen edge)
  Content width:      Screen width − 32dp
  Card gap:           12dp between stacked cards
  Section gap:        24dp between sections
  Bottom nav height:  80dp (including safe area)
  Top bar height:     56dp (+ status bar)

TOUCH TARGETS (WCAG compliance)
─────────────────────────────────────────────────────────────
  Minimum:   48×48dp for all interactive elements
  Preferred: 56×56dp for primary actions
  Icon buttons: 48×48dp touch target, 24dp visual icon
```

---

## 10. ICONOGRAPHY

```
ICON STYLE
─────────────────────────────────────────────────────────────
  Library:    Material Symbols (Rounded variant) — M3 native
  Style:      Rounded, not sharp or outlined
  Default:    24dp · weight 400 · grade 0 · optical size 24
  Emphasis:   24dp · weight 600 · grade 200 (for active nav)

ICON SIZES
─────────────────────────────────────────────────────────────
  16dp  → Inline with body text, badge icons
  20dp  → Chip icons, dense list icons
  24dp  → Standard (navigation, buttons, list items)
  32dp  → Emphasis icons (onboarding, section markers)
  40dp  → Category circle icons (transaction rows)
  48dp  → Empty state illustrations
  64dp  → Large empty state, success screens
  80dp  → Goal/persona hero icons

NAVIGATION ICONS
─────────────────────────────────────────────────────────────
  Home       → home_filled (active) / home (inactive)
  Wallet     → account_balance_wallet (filled/outlined)
  Analytics  → bar_chart (filled/outlined)
  AI Coach   → psychology (filled/outlined)
  Profile    → person (filled/outlined)

CATEGORY ICONS (40dp circles)
─────────────────────────────────────────────────────────────
  Food        🍔 → restaurant · Orange/400 circle
  Transport   🚌 → directions_bus · Blue/400 circle
  Education   📚 → school · Violet/400 circle
  Entertainment 🎮 → sports_esports · Teal/400 circle
  Shopping    🛒 → shopping_cart · Pink/400 circle
  Bills       📱 → receipt · Amber/400 circle
  Healthcare  💊 → health_and_safety · Green/400 circle
  Income      💰 → payments · Teal/400 circle
  Savings     🏦 → savings · Indigo/400 circle
  Others      📦 → category · Neutral/400 circle

AI / GEMINI ICON (◈)
─────────────────────────────────────────────────────────────
  Custom: Four-pointed star / spark symbol
  Color: Teal/400 (default) · White (on dark headers)
  Used: AI Chat header, AI badges, onboarding, splash
```

---

## 11. BOTTOM NAVIGATION

```
STRUCTURE
─────────────────────────────────────────────────────────────
  Height:         80dp total (56dp nav + safe area inset)
  Background:     Neutral/900 · no border, subtle elevation shadow
  Tab count:      5 tabs (optimal for M3 Navigation Bar)
  Icon size:      24dp
  Label:          Label Small · 11sp

TABS
─────────────────────────────────────────────────────────────
  1. Home    → home / home_outlined
  2. Wallet  → account_balance_wallet / _outlined
  3. Stats   → bar_chart / bar_chart_outlined
  4. Coach   → psychology / psychology_outlined
  5. Profile → person / person_outlined

ACTIVE STATE
─────────────────────────────────────────────────────────────
  Indicator pill:  64×32dp · Indigo/500 at 12% opacity
  Icon:            Indigo/400 filled
  Label:           Indigo/400 · weight 600

INACTIVE STATE
─────────────────────────────────────────────────────────────
  Icon:  Neutral/500 outlined
  Label: Neutral/500 · weight 400

ANIMATION
─────────────────────────────────────────────────────────────
  Tab switch: Indicator pill slides between positions
              Duration: 300ms · ease-in-out-cubic
  Icon:       Cross-fade filled ↔ outlined · 200ms
```

---

## 12. MOTION GUIDELINES

```
DURATION SCALE
─────────────────────────────────────────────────────────────
  Instant      0ms     → State toggles, color fills
  Micro        100ms   → Ripple feedback
  Short        200ms   → Icon state changes, hover
  Medium       300ms   → Screen transitions, bottom sheets
  Long         500ms   → Chart draws, progress bars
  Very Long    800ms   → Counter animations, hero reveals
  Celebration  1200ms  → Goal completion, confetti

EASING CURVES
─────────────────────────────────────────────────────────────
  Standard:       cubic-bezier(0.2, 0, 0, 1)   — most UI elements
  Decelerate:     cubic-bezier(0, 0, 0, 1)      — elements entering screen
  Accelerate:     cubic-bezier(0.3, 0, 1, 1)    — elements leaving screen
  Emphasized:     cubic-bezier(0.2, 0, 0, 1)    — M3 emphasized motion
  Spring (FAB):   stiffness=300, damping=28      — bounce feel

TRANSITION PATTERNS
─────────────────────────────────────────────────────────────
  Screen Enter:
    → Fade in + slide up 24dp
    → Duration: 300ms · Decelerate easing
    → Stagger child elements: 60ms between

  Screen Exit:
    → Fade out + slide down 12dp
    → Duration: 200ms · Accelerate easing

  Bottom Sheet:
    → Slides up from bottom
    → Duration: 350ms · Spring easing
    → Scrim fades in: Neutral/950 at 60%

  Card Press:
    → Scale down to 0.97 on press
    → Scale back to 1.0 on release
    → Duration: 100ms + 150ms

  Ripple:
    → Touch ripple: White/15% expanding circle
    → Duration: 300ms · Standard easing

  List Stagger:
    → Each list item: 60ms delay after previous
    → Fade in + slide up 8dp

LOADING STATES
─────────────────────────────────────────────────────────────
  Skeleton shimmer:
    → Base: Neutral/800
    → Shimmer: Neutral/700 → Neutral/600 gradient
    → Animation: 1.5s infinite sweep left to right

  Spinner:
    → Circular indeterminate · 24dp or 40dp
    → Stroke: 2.5dp · Indigo/400
    → Rotation: 360° · 1.2s linear infinite

  Progress bar (linear):
    → Indeterminate: sliding bar across width
    → Determinate: fills from left with ease-out

AI TYPING INDICATOR
─────────────────────────────────────────────────────────────
  3 dots · 8dp each · Neutral/400
  Scale animation: 0.6 → 1.0 → 0.6
  Duration: 600ms per dot · 200ms stagger
  Loop: infinite
```

---

## 13. NAVIGATION PATTERNS

```
PRIMARY NAVIGATION
─────────────────────────────────────────────────────────────
  Type:       M3 Navigation Bar (bottom)
  Tabs:       Home · Wallet · Stats · Coach · Profile
  Behavior:   Saves scroll position per tab
              Tapping active tab scrolls to top

SECONDARY NAVIGATION
─────────────────────────────────────────────────────────────
  Type:       M3 Navigation Drawer (modal)
  Trigger:    Hamburger icon on Dashboard top bar
  Contents:
    User avatar + name + email
    ─────────────────
    📊 Budget Planner
    🎯 Savings Goals
    📄 Financial Reports
    🔔 Notifications
    ⚙  Settings
    ─────────────────
    🚪 Logout

SCREEN HIERARCHY
─────────────────────────────────────────────────────────────
  Level 1 (Bottom nav tabs):
    Dashboard → Transactions → Analytics → AI Hub → Profile

  Level 2 (Pushed screens, back button):
    AI Hub → AI Chat
    Budget Planner (from drawer)
    Savings Goals (from drawer)
    Reports (from drawer)
    Notifications (from bell icon)

  Level 3 (Bottom sheets / modals):
    Add Transaction
    Edit Budget
    Add Savings Goal
    Transaction Detail
    Edit Profile

  Level 4 (Dialogs):
    Delete Confirmation
    Reset Data Confirmation
    Date Picker
```

---

## FINAL DESIGN PRINCIPLES SUMMARY

```
┌─────────────────────────────────────────────────────────────┐
│                  FINSIGHT AI DESIGN DNA                      │
│                                                             │
│  1. DARK BY DEFAULT                                         │
│     Deep navy/indigo backgrounds project seriousness        │
│     and reduce eye strain during late-night budgeting       │
│                                                             │
│  2. DATA IS THE HERO                                        │
│     Every screen exists to surface a number,                │
│     a trend, or an insight. No decorative noise.            │
│                                                             │
│  3. AI HAS A PERSONALITY                                    │
│     Teal/400 is the AI's signature color.                   │
│     Every AI-generated element uses it.                     │
│     Users learn to trust teal = intelligent insight.        │
│                                                             │
│  4. MOTION COMMUNICATES STATE                               │
│     Charts animate. Balances count up. Bars fill.           │
│     Motion is information, not decoration.                  │
│                                                             │
│  5. EMPTY STATES INVITE ACTION                              │
│     No blank screens. Every empty state is an              │
│     opportunity with a clear CTA.                           │
│                                                             │
│  6. PREMIUM THROUGH RESTRAINT                               │
│     One brand color. One accent. Generous whitespace.       │
│     Precision over decoration.                              │
│                                                             │
│  7. TRUST THROUGH CONSISTENCY                               │
│     Every card, every button, every label follows           │
│     the same rules. Consistency = credibility.              │
└─────────────────────────────────────────────────────────────┘
```
