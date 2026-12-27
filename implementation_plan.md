# FinSight AI — Implementation Plan
### Redesign: Student Project → Premium Fintech Application
#### Based on Design Specification v1.0

---

> [!IMPORTANT]
> **Rule:** No milestone touches more than 4 source files simultaneously.
> Every milestone must leave the app in a **working, buildable state** before the next begins.
> Test on a physical device after each milestone. Do not skip.

---

## MILESTONE MAP (Priority Order)

```
M1  ── Design System Foundation          [HIGHEST IMPACT — Unblocks all]
M2  ── Navigation Shell Redesign         [Unblocks all screens]
M3  ── Dashboard Screen                  [Highest visibility]
M4  ── Add Transaction Sheet             [Core user action]
M5  ── AI Hub Screen                     [Demo wow factor #1]
M6  ── AI Chat Screen                    [Demo wow factor #2]
M7  ── Analytics Screen & Charts         [Visual impact]
M8  ── Transactions Screen               [Core functionality]
M9  ── Budget Planner Screen             [Financial intelligence]
M10 ── Savings Goals Screen              [Emotional engagement]
M11 ── Auth + Onboarding Screens         [First impression]
M12 ── Reports Screen                    [Professional credibility]
M13 ── Notifications Screen              [Intelligence layer]
M14 ── Profile Screen                    [Polish & trust]
M15 ── Backend Hardening & Polish        [Production readiness]
```

---

## MILESTONE 1 — Design System Foundation

### Objective
Replace the current basic theme with the full premium design system.
This is the **prerequisite for every other milestone** — colors, fonts, and spacing
must be correct before any screen is touched. After this milestone, even unchanged
screens will look measurably better.

### Screens Involved
All screens inherit from the theme — no individual screen work yet.

### Estimated Risk: 🟡 MEDIUM
Theme changes affect every composable. Build may break if token names change.
Must be done carefully with backwards-compatible naming.

---

### Files Modified

#### Android App

| File | Action | Change |
|---|---|---|
| `ui/theme/Color.kt` | **REPLACE** | Full color palette: Indigo, Teal, Violet, Neutral scales, semantic colors |
| `ui/theme/Type.kt` | **REPLACE** | Full typography scale: Inter + JetBrains Mono, 15 type levels |
| `ui/theme/Theme.kt` | **REPLACE** | Dark theme tokens, elevation mappings, shape system |
| `app/build.gradle.kts` | **MODIFY** | Add Inter + JetBrains Mono Google Fonts dependency |

#### New Files to Create

| File | Purpose |
|---|---|
| `ui/theme/Spacing.kt` | Spacing constants: sp0 through sp16 |
| `ui/theme/Elevation.kt` | Elevation level constants (Level 0–5) |
| `ui/theme/CornerRadius.kt` | Corner radius constants: rNone through rFull |
| `ui/theme/AppIcons.kt` | Central icon mapping: category → MaterialSymbol |

---

### Backend Changes
None.

### Frontend Changes
- **Color.kt:** Define all color tokens.
  - `val Indigo950`, `Indigo900` ... `Indigo100`
  - `val Teal900` ... `Teal200`
  - `val Violet900` ... `Violet500`
  - `val Neutral950` ... `Neutral100`
  - `val Success`, `val Warning`, `val Danger`, `val Info`
  - `val BrandGradientStart`, `val BrandGradientEnd`
  - Category colors: `val FoodColor`, `val TransportColor`, etc.

- **Type.kt:** Define full M3 typography scale.
  - Load Inter via `FontFamily` with weights 400, 500, 600, 700
  - Load JetBrains Mono for amount displays
  - Override all M3 type slots

- **Theme.kt:** Configure `MaterialTheme` with dark color scheme only (for demo).
  Map: `primary=Indigo500`, `background=Neutral950`, `surface=Neutral900`,
  `surfaceVariant=Neutral800`, `error=Danger`, `onPrimary=White`, etc.

- **Spacing.kt:** `object Spacing { val xs=4.dp; val sm=8.dp ... val xxl=64.dp }`

- **CornerRadius.kt:** `object Radius { val none=0.dp; val xs=4.dp ... val full=9999.dp }`

### API Changes
None.

### Database Changes
None.

---

### Testing Checklist
- [ ] App compiles without errors after theme changes
- [ ] App launches successfully on device/emulator
- [ ] Dashboard background is `Neutral/950` (near-black, not pure black)
- [ ] Primary buttons render with `Indigo/500` fill
- [ ] Text is readable at all sizes on dark background
- [ ] No hardcoded color references remain in `Color.kt` (all named tokens)
- [ ] Bottom navigation bar reflects new theme colors
- [ ] Card backgrounds are `Neutral/900` (not white)

---

## MILESTONE 2 — Navigation Shell Redesign

### Objective
Redesign the outer app frame: bottom navigation bar, navigation drawer, top app bars,
and screen routing. After this milestone, navigating between screens feels premium
even if individual screens are not yet redesigned.

### Screens Involved
- `MainActivity.kt` (entire navigation shell)
- All screens (top bar inherited)

### Estimated Risk: 🟡 MEDIUM
`MainActivity.kt` is the highest-risk file — routing logic must remain intact.
The drawer and bottom nav are self-contained enough to refactor safely.

---

### Files Modified

| File | Action | Change |
|---|---|---|
| `MainActivity.kt` | **MODIFY** | Full bottom nav + drawer redesign |

#### New Files to Create

| File | Purpose |
|---|---|
| `ui/components/AppTopBar.kt` | Reusable top app bar composable with brand mark, avatar, notification bell |
| `ui/components/AppBottomNav.kt` | Redesigned bottom navigation bar composable |
| `ui/components/AppDrawer.kt` | Navigation drawer: user profile card + menu items |

---

### Backend Changes
None.

### Frontend Changes

**`AppBottomNav.kt`:**
- 5-tab M3 `NavigationBar` with indicator pill
- `containerColor = Neutral900`, `tonalElevation = 0.dp`
- Custom `NavigationBarItemColors`: `selectedIconColor=Indigo400`, `indicatorColor=Indigo500.copy(alpha=0.12f)`, `unselectedIconColor=Neutral500`
- Active tab uses filled icon; inactive uses outlined icon
- Tab switch animation: 300ms ease-in-out slide of indicator pill
- Labels: `labelSmall` typography, 11sp

**`AppTopBar.kt`:**
- Brand mark "◈" left-aligned
- App name "FinSight AI" — `titleMedium` weight 700
- Right side: `IconButton` (bell, badge overlay for count) + avatar circle (first letter, 32dp)
- `containerColor = Neutral950` (matches background, no visible bar)

**`AppDrawer.kt`:**
- `ModalDrawerSheet` width=320dp
- Top: avatar (64dp circle, Indigo600 bg, first letter), name, email
- `HorizontalDivider` (Neutral700)
- `LazyColumn` of `NavigationDrawerItem` with icons
- Bottom: logout item with Danger color tint
- `drawerContainerColor = Neutral900`

**`MainActivity.kt`:**
- Replace existing nav items with new `AppBottomNav` composable
- Replace drawer content with `AppDrawer` composable
- Add `AnimatedContent` screen transitions: fadeIn + slideInVertically entering, fadeOut exiting
- Fix `Screen.Settings` routing

### API Changes
None.

### Database Changes
None.

---

### Testing Checklist
- [ ] All 5 bottom nav tabs navigate correctly with no crashes
- [ ] Active tab shows filled icon + Indigo indicator pill
- [ ] Inactive tabs show outlined icon + Neutral color
- [ ] Navigation drawer opens/closes with correct animation
- [ ] User name and email display correctly in drawer header
- [ ] Notification bell badge shows count from `viewModel.notifications`
- [ ] Logout from drawer signs out and returns to Auth screen
- [ ] Back button behavior is correct (no double-back issues)
- [ ] Screen transition animation feels smooth (no jank)
- [ ] Bottom nav is not visible on Auth, Onboarding, Chat screens
- [ ] Drawer closes after selecting a menu item

---

## MILESTONE 3 — Dashboard Screen

### Objective
The Dashboard is the most-seen screen in the app and the first thing a lecturer will look at.
Redesign it to feel like a flagship fintech home screen with a balance hero card, AI insight
card, budget health section, and recent transactions.

### Screens Involved
- `v3/DashboardScreenV3.kt` — full redesign

### Estimated Risk: 🟢 LOW
Self-contained screen. ViewModel data contracts don't change. Only UI changes.

---

### Files Modified

| File | Action | Change |
|---|---|---|
| `v3/DashboardScreenV3.kt` | **REPLACE** | Complete UI redesign |

#### New Files to Create

| File | Purpose |
|---|---|
| `ui/components/BalanceHeroCard.kt` | Balance card composable with gradient bg, income/expense pills |
| `ui/components/AIInsightCard.kt` | AI coach insight composable with teal left border |
| `ui/components/BudgetHealthRow.kt` | Single budget progress row composable |
| `ui/components/TransactionRow.kt` | Single transaction row composable (reused across app) |

---

### Backend Changes
None.

### Frontend Changes

**`BalanceHeroCard.kt`:**
- Background: `Brush.linearGradient([Indigo900, Violet900])`, corner `r-xl` (20dp)
- "TOTAL WALLET BALANCE" — `labelMedium` all-caps, Neutral400
- Balance amount: `JetBrains Mono DisplayLarge`, White, count-up animation (0 → value, 800ms ease-out)
- Change indicator: arrow + "RM X.XX" — Green400 if positive, Red400 if negative
- Bottom pills: "Spent" (Red400) and "Saved" (Teal400) in `Neutral800` pill containers

**`AIInsightCard.kt`:**
- Background: `Indigo900`, corner `r-lg` (16dp), 4dp left border `Teal400`
- Header row: "◈ AI Coach Insight" — `Teal400`
- Body: advice text from `viewModel.aiState`
- Spending class badge: small colored pill — Green/Yellow/Red based on RF result
- Persona badge: small Neutral700 chip
- "View Full Analysis →" teal text button routes to AI Hub screen

**`BudgetHealthRow.kt`:**
- Icon circle (40dp, category color fill) + name + "RM X / RM Y"
- Animated `LinearProgressIndicator` — color changes: Green <60%, Amber 60-85%, Red >85%
- Over-budget shows warning icon + RM overage text
- Progress fills on first render: 500ms ease-out

**`TransactionRow.kt`:**
- 72dp height card, `Neutral900` bg, `r-lg` corner
- Left: 40dp circle icon (category color + Material icon)
- Middle: Transaction name (`titleSmall`) + category · time (`labelSmall` Neutral400)
- Right: Amount (`JetBrains Mono titleMedium`) — Red400 expense, Teal400 income

**`DashboardScreenV3.kt`:**
- `LazyColumn` layout (scroll entire page)
- Section headers in `labelLarge`, Neutral500, ALL CAPS
- "See all →" right-aligned teal text buttons
- Quick action pills (4): Add Expense, Add Income, Stats, More — 72dp square, Neutral800 bg
- Extended FAB: appears on scroll-up, collapses to circle on scroll-down
- Skeleton loading: 3 shimmer blocks before data loads
- Empty state: icon + "No transactions yet" + CTA button

### API Changes
None.

### Database Changes
None.

---

### Testing Checklist
- [ ] Balance hero card displays correct balance (income minus expense)
- [ ] Balance counts up from 0 on first load
- [ ] Gradient background renders correctly (Indigo → Violet, no banding)
- [ ] AI Insight card displays non-empty advice text
- [ ] Spending class badge shows correct color (Green/Amber/Red)
- [ ] Budget rows show correct progress bar colors per threshold
- [ ] Over-budget row shows warning icon and red bar
- [ ] Recent transactions show correct amounts with correct colors (red/teal)
- [ ] "See all →" navigates to Transactions screen
- [ ] FAB appears on scroll-up, collapses on scroll-down
- [ ] FAB opens Add Transaction sheet
- [ ] Loading skeleton displays before data is ready
- [ ] Empty state displays when no transactions exist
- [ ] Screen scrolls smoothly without jank
- [ ] No layout overflow or clipped content

---

## MILESTONE 4 — Add Transaction Bottom Sheet

### Objective
The Add Transaction sheet is the most-used interaction in the app.
Redesign it to be fast, beautiful, and error-free.

### Screens Involved
- Triggered from Dashboard FAB + Transactions "+" button

### Estimated Risk: 🟢 LOW
New composable extracted from existing logic. ViewModel functions don't change.

---

### Files Modified

| File | Action | Change |
|---|---|---|
| `v3/TransactionsScreenV3.kt` | **MINOR MODIFY** | Remove inline sheet, reference new component |
| `v3/DashboardScreenV3.kt` | **MINOR MODIFY** | FAB triggers new sheet |

#### New Files to Create

| File | Purpose |
|---|---|
| `ui/components/AddTransactionSheet.kt` | Full bottom sheet: type selector, amount input, category picker, date, save |
| `ui/components/CategoryPicker.kt` | Horizontal scrollable category chip row with icons |

---

### Backend Changes
None.

### Frontend Changes

**`AddTransactionSheet.kt`:**
- `ModalBottomSheet` with `SheetState` (M3)
- Drag handle: 32×4dp pill, Neutral600, centered top
- **Segmented control:** "Expense | Income" toggle
- **Amount input:** Large centered field. "RM" prefix, amount in `JetBrains Mono DisplayMedium`. Bottom border only: 2dp Indigo500. Placeholder: "0.00"
- **Category picker:** `LazyRow` of 64×64dp icon+label tiles. Selected: Indigo600 fill.
- **Description field:** Outlined text field, optional
- **Date field:** Tappable row → opens `DatePickerDialog`
- **Save button:** Primary full-width button, 56dp
- **Success state:** ✓ checkmark animation + auto-dismiss after 1200ms
- **Validation:** Amount > 0 required. Category required. Shake animation on invalid submit.

**`CategoryPicker.kt`:**
- Horizontal `LazyRow`, 8dp item spacing
- Each item: icon circle (48dp) + Text label — 64×72dp total touch area
- Selected item scales to 1.05x with spring animation

### API Changes
None. Calls existing `viewModel.addTransaction()`.

### Database Changes
None. Saves to existing Room schema.

---

### Testing Checklist
- [ ] Sheet opens from Dashboard FAB and Transactions "+" button
- [ ] Sheet slides up smoothly with scrim appearing
- [ ] Expense/Income toggle correctly switches amount color (Red/Teal)
- [ ] Amount input accepts decimal values correctly
- [ ] Keyboard appears automatically on sheet open
- [ ] All 8 categories are visible and tappable
- [ ] Category selection visually highlights correctly
- [ ] Date defaults to today and shows formatted string
- [ ] Date picker opens and updates date field
- [ ] Save button is disabled when amount is 0
- [ ] Saving creates transaction and shows success state
- [ ] Success state auto-dismisses after 1.2 seconds
- [ ] Transaction appears immediately in Dashboard and Transactions list
- [ ] Sheet dismisses correctly on drag down
- [ ] No keyboard overlap issues on short devices

---

## MILESTONE 5 — AI Hub Screen

### Objective
The AI Hub is the signature "wow" screen for the lecturer demo.
This screen must make it immediately clear that the app uses real AI.

### Screens Involved
- `v3/AIHubScreenV3.kt` — complete redesign

### Estimated Risk: 🟢 LOW
Self-contained screen. All data already available from `viewModel.aiState`.

---

### Files Modified

| File | Action | Change |
|---|---|---|
| `v3/AIHubScreenV3.kt` | **REPLACE** | Complete UI redesign |

#### New Files to Create

| File | Purpose |
|---|---|
| `ui/components/PersonaHeroCard.kt` | Gradient persona card with name, description, confidence bar |
| `ui/components/HealthScoreGauge.kt` | Arc gauge composable for health score (0–100) |
| `ui/components/SpendingClassSlider.kt` | Visual 3-stage Low/Moderate/High indicator |
| `ui/components/RecommendationCard.kt` | AI recommendation card with teal left border |

---

### Backend Changes
None.

### Frontend Changes

**`PersonaHeroCard.kt`:**
- Full-width, 160dp height, `r-xl` corner
- Background: `Brush.linearGradient([Indigo900, Violet900], angle=135°)`
- Top-right: "POWERED BY AI" — `labelSmall`, Teal400
- Center: large icon (56dp) + Persona name (`headlineSmall`, White, Bold)
- Body: Persona description (`bodyMedium`, Neutral300)
- Bottom: "Confidence" label + `LinearProgressIndicator` (Teal400 fill)

**`HealthScoreGauge.kt`:**
- Custom `Canvas` composable
- 240° arc, starts at 150°
- Background arc: `Neutral700` stroke, 12dp width
- Foreground arc: gradient sweep `Red500 → Amber400 → Green400`
- Score fills from 0° to target over 1000ms ease-out on first composition
- Center: score number (`displayMedium`, `JetBrains Mono`) + category string
- Below gauge: 3 breakdown rows (checkmark Green / warning Amber items)

**`SpendingClassSlider.kt`:**
- Horizontal track with 3 labeled stops: "Low | Moderate | High"
- Track: 4dp height, gradient `Green400 → Amber400 → Red500`
- Pointer: 12dp circle, `Indigo400`, slides to position over 500ms
- Below: current class in color + explanation text

**`RecommendationCard.kt`:**
- `Neutral800` bg, `r-lg` corner, 4dp left border `Teal400`
- Lightbulb icon + recommendation text
- Staggered reveal: each card fades in 100ms after previous

**`AIHubScreenV3.kt` layout:**
1. `PersonaHeroCard`
2. "AI HEALTH SCORE" section label + `HealthScoreGauge`
3. "SPENDING CLASSIFICATION" section label + `SpendingClassSlider`
4. "AI RECOMMENDATIONS" section label + List of `RecommendationCard`
5. "Chat with your AI Coach →" entry card at bottom

> [!NOTE]
> The `recomputeAISubsystem()` data-feeding bug (zeroed arrays) is addressed in M15.
> UI design work is separate from the data fix.

### API Changes
None.

### Database Changes
None.

---

### Testing Checklist
- [ ] Persona hero card renders gradient correctly (no banding)
- [ ] Persona name and description display from ViewModel state
- [ ] Confidence bar fills to correct percentage
- [ ] Health score gauge draws arc correctly (not exceeding 240°)
- [ ] Gauge fill animates on screen entry
- [ ] Spending class pointer positions at correct segment
- [ ] RF explanation text is visible and readable
- [ ] Recommendation cards display with teal left border
- [ ] "Chat with AI Coach" button navigates to AI Chat screen
- [ ] All sections scroll smoothly in LazyColumn
- [ ] No data causes graceful empty states (not crashes)

---

## MILESTONE 6 — AI Chat Screen

### Objective
Build a Gemini-quality chat interface. This is the most technically complex UI screen
but has massive demo impact.

### Screens Involved
- `v3/AIChatScreenV3.kt` — redesign + Gemini integration fix

### Estimated Risk: 🔴 HIGH
`GeminiService.kt` is currently broken. Must fix package, syntax errors, and wire correctly.
**Decouple UI from API so chat UI works even if Gemini call fails.**

---

### Files Modified

| File | Action | Change |
|---|---|---|
| `v3/AIChatScreenV3.kt` | **REPLACE** | Full Gemini-style chat UI |
| `app/GeminiService.kt` | **DELETE** | Misplaced file — move to correct location |
| `ui/viewmodel/FinSightViewModel.kt` | **MODIFY** | Add chat state + `sendChatMessage()` function |

#### New Files to Create

| File | Purpose |
|---|---|
| `ai/GeminiService.kt` | Fixed Gemini service in correct package (`com.example.ai`) |
| `ai/ChatMessage.kt` | Data class: id, role (USER/AI), content, timestamp, isLoading |
| `ui/components/ChatBubble.kt` | Message bubble composable (user left, AI right with ◈ icon) |
| `ui/components/TypingIndicator.kt` | Animated 3-dot pulsing indicator |

---

### Backend Changes
None.

### Frontend Changes

**`ChatMessage.kt`:**
- `data class ChatMessage(id, role: Role, content, timestamp, isLoading: Boolean)`
- `enum class Role { USER, AI }`

**`GeminiService.kt` (new, correct location — `com.example.ai`):**
- Uses Firebase AI SDK (`firebase.ai` already in dependencies)
- `suspend fun chat(history, userMessage, contextSummary): String`
- System prompt: "You are FinSight AI Coach for Malaysian university students. [user data context]"
- Error: returns "I'm having trouble connecting. Please check your internet connection."

**`TypingIndicator.kt`:**
- 3 dots (8dp circles, Neutral400)
- Infinite `InfiniteTransition`: each dot scales `0.6f → 1.0f → 0.6f` over 600ms
- 200ms stagger between each dot

**`ChatBubble.kt`:**
- User bubble: left-aligned, `Neutral700` bg, `bodyMedium`, White
- AI bubble: right-aligned, `Indigo800` bg
- AI bubble header: "◈" spark icon (Teal400, 16dp)
- Timestamp: `labelSmall`, Neutral500, below each bubble
- `AnimatedVisibility` reveal: slide up + fade in 300ms

**`AIChatScreenV3.kt`:**
- No scaffold bottom nav (full-screen experience)
- Top bar: "← AI Coach" + "◈" icon
- Context chip: "📊 Based on [Month] data"
- `LazyColumn` (`reverseLayout=true` — newest at bottom)
- Welcome bubble appears first (pre-loaded AI message)
- Suggestion chips row: 3 pre-defined questions that auto-send on tap
- Input bar (sticky bottom): text field + send `IconButton` (Indigo500 when has text)
- Empty state (before first message): large ◈ icon + 3 suggestion cards
- `imePadding()` on `LazyColumn` for keyboard handling

**ViewModel additions:**
- `val chatHistory = MutableStateFlow<List<ChatMessage>>(emptyList())`
- `fun sendChatMessage(text: String)` — appends user message, adds loading AI message, calls `GeminiService.chat()`, replaces loading message with response

### API Changes
**New:** `GeminiService.chat()` calls Firebase AI SDK → Gemini Flash 2.5 model.

### Database Changes
Chat history stored in-memory only (ViewModel). Not persisted.

---

### Testing Checklist
- [ ] Chat screen opens from AI Hub without crash
- [ ] Welcome message displays immediately on open
- [ ] User can type a message in input field
- [ ] Send button activates when text is entered
- [ ] User message bubble appears immediately after send
- [ ] Typing indicator (dots) animates while waiting for AI
- [ ] AI response appears after typing indicator
- [ ] Typing indicator disappears when response arrives
- [ ] Scroll stays at bottom as new messages arrive
- [ ] Suggestion chips send pre-defined questions correctly
- [ ] Gemini API error shows error message in AI bubble (no crash)
- [ ] Back button returns to AI Hub
- [ ] Keyboard appears on field tap and list scrolls up correctly
- [ ] Chat history maintains order within session

---

## MILESTONE 7 — Analytics Screen & Charts

### Objective
Replace placeholder analytics with real, animated charts: donut (category breakdown),
line (spending trend), bar (daily averages), and MLP forecast card.

### Screens Involved
- `v3/AnalyticsScreenV3.kt` — complete redesign

### Estimated Risk: 🟡 MEDIUM
Charts require a charting library or custom Canvas drawing.

---

### Files Modified

| File | Action | Change |
|---|---|---|
| `v3/AnalyticsScreenV3.kt` | **REPLACE** | Full chart-based redesign |
| `app/build.gradle.kts` | **MODIFY** | Add Vico chart library dependency |

#### New Files to Create

| File | Purpose |
|---|---|
| `ui/components/DonutChart.kt` | Animated donut/ring chart with category segments (custom Canvas) |
| `ui/components/LineChart.kt` | Bezier line chart with gradient fill and touch tooltip (Vico) |
| `ui/components/BarChartWeekly.kt` | Animated bar chart for daily/weekly spending (Vico) |
| `ui/components/ForecastCard.kt` | MLP AI spending forecast card |
| `ui/components/PeriodSelector.kt` | Weekly/Monthly tab toggle component |

---

### Backend Changes
None.

### Frontend Changes

**Chart Library:** `com.patrykandpatrick.vico:compose:2.x` for line/bar charts.
Custom `Canvas` for donut chart (pixel-perfect control).

**`DonutChart.kt`:**
- Custom `Canvas` composable
- Input: `Map<String, Pair<Double, Color>>`
- Draws arcs with 3dp gap between segments
- Animation: arcs sweep from 0° to target over 800ms (staggered 80ms per segment)
- Center: tappable — shows category name + amount + percentage on segment tap
- Legend below chart: `FlowRow` of colored dots + name + % + RM

**`LineChart.kt`:**
- X-axis: days of current month; Y-axis: auto-scaled
- Line: 2dp, `Indigo400`, Bezier smooth curves
- Area fill: gradient `Indigo400 at 30% → Transparent` below line
- Touch tooltip: `ElevatedCard` showing date + amount + count
- Grid: horizontal dashed lines, `Neutral700`, 1dp

**`BarChartWeekly.kt`:**
- 7 bars (Mon–Sun) or 30 bars (monthly view)
- Bar corner: top `r-sm` (8dp)
- Default: `Indigo500`; current day: `Teal400`; over-budget: `Red500`
- Animation: grow from y=0 upward over 600ms ease-out, 50ms stagger

**`ForecastCard.kt`:**
- Background: `Indigo900`, `r-lg`, 4dp `Teal400` left border
- AI icon + "AI Spending Forecast" header
- Predicted range in `JetBrains Mono headlineMedium`
- Trend indicator with directional color
- Source: `viewModel.apiPrediction.futureSpending`

**`AnalyticsScreenV3.kt` layout:**
1. `PeriodSelector`
2. Spending overview + `DonutChart`
3. "SPENDING TREND" + `LineChart`
4. "DAILY AVERAGE" + `BarChartWeekly`
5. `ForecastCard`
6. Month summary row (Income / Expense / Net)

**Data computation (screen-local):**
```
categoryTotals = transactions.filter(Expense).groupBy(category).sumOf(amount)
dailyTotals = transactions.filter(Expense).groupBy(dateStr).sumOf(amount)
```

### API Changes
None. Forecast card reads from `viewModel.apiPrediction.futureSpending`.

### Database Changes
None.

---

### Testing Checklist
- [ ] Donut chart renders with correct segments for each category
- [ ] Donut segments animate in on screen entry
- [ ] Tapping a segment shows correct category name + amount in center
- [ ] Legend displays all categories with correct colors
- [ ] Line chart renders daily spending for current month
- [ ] Line chart touch shows tooltip with correct date and amount
- [ ] Bar chart shows daily averages for current week
- [ ] Current day bar is highlighted Teal400
- [ ] Forecast card shows actual value from `viewModel.apiPrediction`
- [ ] Period selector switches between Weekly/Monthly views
- [ ] No data shows empty state chart (flat line or empty donut)
- [ ] Charts do not crash on single-transaction datasets
- [ ] Scroll performance remains smooth (60fps) while charts are visible
- [ ] All amounts formatted as "RM X,XXX.XX"

---

## MILESTONE 8 — Transactions Screen

### Objective
Redesign the transaction list with date grouping, search, filter chips,
swipe-to-delete, and in-context transaction detail bottom sheet.

### Screens Involved
- `v3/TransactionsScreenV3.kt` — complete redesign

### Estimated Risk: 🟢 LOW
Swipe-to-delete uses `SwipeToDismiss` (M3). Self-contained changes.

---

### Files Modified

| File | Action | Change |
|---|---|---|
| `v3/TransactionsScreenV3.kt` | **REPLACE** | Full redesign with grouping, search, filter |

#### New Files to Create

| File | Purpose |
|---|---|
| `ui/components/TransactionDetailSheet.kt` | Bottom sheet: full transaction detail + edit/delete actions |
| `ui/components/MonthSummaryBanner.kt` | Sticky banner: Income / Expense / Net for period |
| `ui/components/FilterChipRow.kt` | Scrollable filter chip row: All, Expense, Income, by category |

---

### Backend Changes
None.

### Frontend Changes

**`FilterChipRow.kt`:**
- `LazyRow` of M3 `FilterChip`s: "All", "Expense", "Income", "Food", "Transport", "Education", "Entertainment"
- Active chip: `Indigo600` bg + White text + ✓ leading icon
- Inactive chip: `Neutral800` bg + Neutral400 text

**`MonthSummaryBanner.kt`:**
- `Neutral800` bg, `r-lg` corner, 16dp padding
- 3 columns: Income (Teal400), Spent (Red400), Net (colored by sign)

**`TransactionDetailSheet.kt`:**
- `ModalBottomSheet`
- Large category icon circle (80dp) centered
- Transaction name, category + type, amount (prominent, colored), date + time
- Notes section (if not empty)
- Edit / Delete buttons side-by-side
- Delete → shows confirmation `AlertDialog`

**`TransactionsScreenV3.kt`:**
- Search bar: `OutlinedTextField` styled `Neutral800` bg
- `FilterChipRow`
- `MonthSummaryBanner`
- Grouped `LazyColumn` (TODAY / YESTERDAY / date headers)
- `SwipeToDismiss` wrapping `TransactionRow` — swipe left → delete
- Tap row: opens `TransactionDetailSheet`
- Empty filtered state: message + clear filter button

**ViewModel addition:**
- `fun editTransaction(tx: TransactionEntity)` → calls `repository.updateTransaction(tx)`

### API Changes
None.

### Database Changes
None. Uses existing Room schema.

---

### Testing Checklist
- [ ] Transactions group correctly by date (Today / Yesterday / older dates)
- [ ] Section headers format correctly for all date ranges
- [ ] All filter chips work correctly
- [ ] Search filters by transaction name (case-insensitive)
- [ ] Swipe left reveals delete action
- [ ] Full swipe triggers delete confirmation dialog
- [ ] Partial swipe snaps back to original position
- [ ] Delete confirmation removes transaction correctly
- [ ] Tapping row opens TransactionDetailSheet
- [ ] Detail sheet shows correct data for tapped transaction
- [ ] Edit from detail sheet opens pre-filled Add Transaction sheet
- [ ] Month summary banner shows correct totals
- [ ] Empty filtered state appears with correct message

---

## MILESTONE 9 — Budget Planner Screen

### Objective
Transform the budget screen into a professional financial planning interface with
traffic-light progress bars, AI tips, and quick-edit functionality.

### Screens Involved
- `v3/BudgetPlannerScreenV3.kt` — complete redesign

### Estimated Risk: 🟢 LOW
Straightforward UI redesign. Budget data already in ViewModel.

---

### Files Modified

| File | Action | Change |
|---|---|---|
| `v3/BudgetPlannerScreenV3.kt` | **REPLACE** | Full redesign |

#### New Files to Create

| File | Purpose |
|---|---|
| `ui/components/BudgetCategoryCard.kt` | Full budget card: icon, category, progress bar, remaining amount |
| `ui/components/EditBudgetSheet.kt` | Bottom sheet: amount input + quick-set buttons |
| `ui/components/OverallBudgetSummary.kt` | Header summary: total budget, total spent, remaining |

---

### Frontend Changes

**`OverallBudgetSummary.kt`:**
- `Neutral900` bg card, `r-xl` corner
- "Total Budget", "Total Spent", "Remaining" stats in 3 columns
- Overall progress bar — color changes by overall %
- Animated fill on render

**`BudgetCategoryCard.kt`:**
- 72dp height, `Neutral800` bg, `r-lg`, 16dp padding
- Left: 40dp category circle icon
- Center: Category name + "RM X of RM Y"
- Bottom: animated `LinearProgressIndicator`:
  - `< 60%` → `Green400`; `60–85%` → `Amber400`; `> 85%` → `Red500`
  - `> 100%` → `Red500` + pulsing outline glow animation
- Over-budget: ⚠ icon + "RM X over limit" in `Red400`

**`EditBudgetSheet.kt`:**
- Amount-only sheet
- Quick-set chips: "RM 100", "RM 200", "RM 300", "RM 500"
- "Save Budget" primary button
- Updates via `viewModel.updateBudget(category, amount)`

**`BudgetPlannerScreenV3.kt`:**
- `OverallBudgetSummary`
- "CATEGORY BUDGETS" section label
- `LazyColumn` of `BudgetCategoryCard` (tap to edit, swipe to delete)
- AI Tip card (Teal left border)
- FAB: "＋ Add Budget"

### API Changes
None.

### Database Changes
None. `BudgetEntity` schema unchanged.

---

### Testing Checklist
- [ ] Overall summary shows correct totals
- [ ] All budget categories render with correct icons
- [ ] Progress bars show correct colors for each threshold
- [ ] Over-budget bar pulses (animation)
- [ ] Over-budget shows ⚠ and red text
- [ ] Tapping a card opens edit sheet pre-filled with current amount
- [ ] Quick-set chips update amount field
- [ ] Saving updated budget reflects immediately in progress bar
- [ ] Adding new budget creates new card in list
- [ ] Deleting budget removes card with confirmation
- [ ] AI tip card shows correct category (most overspent)

---

## MILESTONE 10 — Savings Goals Screen

### Objective
Make saving feel rewarding. Goal cards with progress tracking,
deadline warnings, deposit actions, and a memorable goal completion celebration.

### Screens Involved
- `v3/GoalsScreenV3.kt` — complete redesign

### Estimated Risk: 🟢 LOW
Self-contained. Existing ViewModel functions cover all operations.

---

### Files Modified

| File | Action | Change |
|---|---|---|
| `v3/GoalsScreenV3.kt` | **REPLACE** | Full redesign |

#### New Files to Create

| File | Purpose |
|---|---|
| `ui/components/GoalCard.kt` | Goal card: icon, title, progress bar, deadline, deposit button |
| `ui/components/AddGoalSheet.kt` | New goal bottom sheet |
| `ui/components/GoalCelebrationScreen.kt` | Full-screen celebration overlay with confetti |
| `ui/components/DepositSheet.kt` | Quick deposit amount sheet |

---

### Frontend Changes

**`GoalCard.kt`:**
- `Neutral800` bg, `r-xl` corner
- Status pill top-right: "ON TRACK" (Teal), "AT RISK" (Amber), "COMPLETED" (Green), "OVERDUE" (Red)
- Goal icon (40dp circle, category-colored) + title + "RM X of RM Y"
- Animated `LinearProgressIndicator` — 8dp height
- Deadline row, pace row ("RM X/month needed")
- AT RISK shows ⚠ warning in Amber
- "＋ Add Deposit" teal text button
- Completed goal: muted `Neutral700` bg

**Status logic:**
- `COMPLETED`: `currentAmount >= targetAmount`
- `ON TRACK`: monthly pace achievable by target date
- `AT RISK`: falling behind pace by >20%
- `OVERDUE`: target date passed + not complete

**`GoalCelebrationScreen.kt`:**
- `Dialog` full-screen overlay
- Confetti: `Canvas` with 150 random particles, fall animation 2000ms
- ✓ circle (80dp, Teal400) scales from 0 → 1 with spring
- Goal name, amount, ahead-of-schedule message
- "Share Achievement 📤" + "Set Next Goal →" buttons

**`DepositSheet.kt`:**
- "Add to [Goal Name]" title
- Large amount input + quick chips ("RM 50", "RM 100", "RM 200")
- "Add Deposit" button → calls `viewModel.depositToSavingsGoal()`
- If deposit completes goal → show `GoalCelebrationScreen`

### API Changes
None.

### Database Changes
None. `SavingsGoalEntity` schema unchanged.

---

### Testing Checklist
- [ ] All goals display with correct progress and status
- [ ] ON TRACK goals show teal status pill
- [ ] AT RISK goals show amber pill and warning text
- [ ] COMPLETED goals show muted card with green pill
- [ ] Pace calculation shows correct monthly amount needed
- [ ] "Add Deposit" opens DepositSheet correctly
- [ ] Deposit that completes goal triggers celebration screen
- [ ] Confetti animation plays in celebration screen
- [ ] Adding new goal creates card in list
- [ ] Delete goal shows confirmation then removes card
- [ ] Goals sorted: AT RISK first, then ON TRACK, then COMPLETED

---

## MILESTONE 11 — Auth & Onboarding Screens

### Objective
Replace the student-looking Auth/Onboarding screens with premium, animated flows.

### Screens Involved
- `ui/components/AuthScreen.kt` — redesign
- `ui/components/OnboardingScreen.kt` — redesign

### Estimated Risk: 🟡 MEDIUM
Auth is a gated flow — any bug here blocks all app access. Test thoroughly.

---

### Files Modified

| File | Action | Change |
|---|---|---|
| `ui/components/AuthScreen.kt` | **REPLACE** | Premium redesign |
| `ui/components/OnboardingScreen.kt` | **REPLACE** | 3-step premium flow |

#### New Files to Create

| File | Purpose |
|---|---|
| `ui/components/SplashScreen.kt` | Animated splash with logo + progress bar |

---

### Frontend Changes

**`SplashScreen.kt`:**
- `LaunchedEffect(Unit)` delays 1500ms then routes to correct screen
- Logo: `Box` with `Indigo600` background (20dp corner), white "◈" text
- Logo scale animation: `0.6f → 1.0f` spring on composition
- "FinSight AI" text: fade + slide up 12dp, 300ms delay
- Linear progress bar: `Teal400`, fills over 1200ms

**`AuthScreen.kt`:**
- Dark `Neutral950` full screen background
- Small "◈" logo mark top-left (24dp, Indigo400)
- Login view: title, email field, password field (with visibility toggle), "Forgot password?", primary Sign In button, divider, Register link
- Register view (animated transition via `AnimatedContent`)
- Password strength bar: `Red → Amber → Green` as strength improves
- Error state: Red500 border + slide-in error text below field
- Loading state: spinner inside button

**`OnboardingScreen.kt`:**
- Step indicator: 3 circles at top
- `HorizontalPager` between steps
- Step 1: Pocket money range chips + spending category multi-select
- Step 2: Persona selection cards (3) + exam week toggle
- Step 3: Goal category selection cards
- "Skip for now" completes with defaults
- After submit: animated loading screen ("Setting up your profile...")
- Saves to Firestore via `firestoreManager.saveUserProfile()`

### API Changes
None.

### Database Changes
None. Onboarding saves to Firestore (existing path).

---

### Testing Checklist
- [ ] Splash screen displays for ~1.5 seconds then routes correctly
- [ ] Logo animation plays on splash
- [ ] Auth screen shows Login view by default
- [ ] Invalid email shows error state
- [ ] Wrong password shows error message (not crash)
- [ ] Successful login navigates correctly
- [ ] Password strength bar updates as user types
- [ ] Successful register goes to Onboarding
- [ ] Onboarding Step 1 selection chips work
- [ ] Pager swipes between steps
- [ ] Step 3 goal selection saves correctly
- [ ] "Skip for now" completes onboarding with defaults
- [ ] Returning user skips onboarding (Firestore check works)

---

## MILESTONE 12 — Reports Screen

### Objective
Build a professional financial report generator that produces PDF and CSV exports.

### Screens Involved
- `v3/ReportsScreenV3.kt` — complete redesign

### Estimated Risk: 🟢 LOW
Report UI is straightforward. PDF generation uses existing `PdfExporter.kt`.

---

### Files Modified

| File | Action | Change |
|---|---|---|
| `v3/ReportsScreenV3.kt` | **REPLACE** | Full redesign |
| `report/PdfExporter.kt` | **MODIFY** | Improve PDF layout and add AI summary section |

#### New Files to Create

| File | Purpose |
|---|---|
| `ui/components/ReportPreviewCard.kt` | Live preview card resembling a mini financial statement |

---

### Frontend Changes

**`ReportPreviewCard.kt`:**
- Header: "FinSight AI Financial Report" + user name + period
- Stats rows: Income (Teal), Total Expense (Red), Net Savings (colored), Savings Rate %
- "Top Categories" numbered list
- "AI Assessment" section: Persona + Health Score

**`ReportsScreenV3.kt`:**
- Period type tabs: "Monthly" | "Custom Range"
- Month/date selector → DateRangePicker dialog
- `ReportPreviewCard` (live-updates when period changes)
- Export option cards: "📄 PDF", "📊 CSV", "📤 Share"

**`PdfExporter.kt` improvements:**
- Add FinSight AI branding in PDF header
- Add colored section headings
- Add persona and health score section

### API Changes
None.

### Database Changes
None.

---

### Testing Checklist
- [ ] Monthly tab shows correct month's data
- [ ] Preview card updates when period changes
- [ ] Income, Expense, Net totals correct for selected period
- [ ] Top categories list sorted by amount descending
- [ ] PDF export generates file without crash
- [ ] PDF file opens in a PDF viewer correctly
- [ ] CSV export generates correct column headers and data rows
- [ ] Share sheet opens for both PDF and CSV
- [ ] Empty period shows RM 0.00 values, not crash

---

## MILESTONE 13 — Notifications Screen

### Objective
Make notifications feel like a smart financial assistant's message feed.

### Screens Involved
- `v3/NotificationsScreenV3.kt` — redesign

### Estimated Risk: 🟢 LOW
Simple list-based screen. Notification data already in ViewModel.

---

### Files Modified

| File | Action | Change |
|---|---|---|
| `v3/NotificationsScreenV3.kt` | **REPLACE** | Full redesign with type-coded cards |

#### New Files to Create

| File | Purpose |
|---|---|
| `ui/components/NotificationCard.kt` | Single notification card with type-based left border color |

---

### Frontend Changes

**`NotificationCard.kt`:**
- `Neutral900` bg, `r-lg` corner
- 4dp left accent border, color by type:
  - `budget` → `Red500`; `goal` → `Indigo500`; `mlp` → `Teal400`; weekly → `Blue400`
- Header: type icon + type label (`Teal400`) + timestamp right-aligned
- Body: notification message (`bodyMedium`, Neutral300)
- Swipe-to-dismiss

**`NotificationsScreenV3.kt`:**
- Top bar: "Notifications" + "Clear All" text button (Danger color)
- Filter chips: "All", "Alerts", "Goals", "AI Tips"
- Grouped by date: TODAY / YESTERDAY / etc.
- `LazyColumn` of `NotificationCard` with staggered reveal
- Empty state: bell icon + "All quiet here" + body text

### API Changes
None.

### Database Changes
None. Notifications remain in-memory.

---

### Testing Checklist
- [ ] Budget alert notifications show Red left border
- [ ] Goal notifications show Indigo left border
- [ ] AI insight notifications show Teal left border
- [ ] Timestamps display correctly ("2 hours ago", "Yesterday")
- [ ] "Clear All" removes all notifications
- [ ] Filter chips correctly filter by type
- [ ] Swipe-to-dismiss removes individual notification
- [ ] Empty state displays when no notifications exist
- [ ] Bell icon badge on Dashboard reflects notification count
- [ ] Budget alert fires when expense exceeds budget limit

---

## MILESTONE 14 — Profile Screen

### Objective
Make the Profile screen feel like a premium banking app's settings page.

### Screens Involved
- `v3/ProfileScreenV3.kt` — redesign

### Estimated Risk: 🟢 LOW
Largely cosmetic. Existing settings actions unchanged.

---

### Files Modified

| File | Action | Change |
|---|---|---|
| `v3/ProfileScreenV3.kt` | **REPLACE** | Full redesign |

#### New Files to Create

| File | Purpose |
|---|---|
| `ui/components/SettingsRow.kt` | Single settings row: icon + label + optional trailing (chevron, switch, value) |
| `ui/components/SettingsSection.kt` | Grouped settings section with section label + card container |

---

### Frontend Changes

**`SettingsRow.kt`:**
- 56dp height, 16dp horizontal padding
- Left: 24dp icon (Neutral400) + Label (`bodyLarge`, White)
- Trailing: `Switch`, `Text` value, chevron icon, or none
- `HorizontalDivider` between rows

**`SettingsSection.kt`:**
- Section label: `labelMedium`, Neutral500, ALL CAPS
- Card wrapper: `Neutral800` bg, `r-lg` corner

**`ProfileScreenV3.kt`:**
- Profile hero card: Indigo900 bg, avatar (72dp), name, email, persona + health score chips
- "ACCOUNT" section: Edit Profile, Change Password, Monthly Budget Goal, Pocket Money Setting
- "PREFERENCES" section: Dark Mode toggle, Notifications toggle
- "DATA & PRIVACY" section: Export All Data, Reset All Data (Red text)
- Logout button (Red/400 text)
- Version footer

**ViewModel additions:**
- `fun updatePocketMoney(amount: Double)` — updates `pocketMoneyPref`
- `var notificationsEnabled = MutableStateFlow(true)`

**Reset confirmation:**
- `AlertDialog` with "Type DELETE to confirm" text field
- "Delete" button disabled until correct input typed

### API Changes
None.

### Database Changes
None.

---

### Testing Checklist
- [ ] Profile hero card shows correct name, email, persona, score
- [ ] All settings rows display with correct icons and labels
- [ ] Dark mode toggle visual state persists within session
- [ ] Pocket Money setting opens input dialog and updates preference
- [ ] "Reset All Data" button shows confirmation dialog
- [ ] Confirmation dialog's "Delete" button is disabled until "DELETE" typed
- [ ] Successful reset clears all transactions and navigates to Dashboard
- [ ] Logout signs out and navigates to Auth screen
- [ ] Version number displays correctly

---

## MILESTONE 15 — Backend Hardening & App-Wide Polish

### Objective
Fix all critical bugs, harden the backend for demo reliability, and add final polish:
animations, empty states, error states, loading states, and the `recomputeAISubsystem()` data bug.

### Screens Involved
All screens (polish pass) + Python FastAPI server

### Estimated Risk: 🟡 MEDIUM
Backend changes may require re-testing on device with new server config.

---

### Files Modified

**Backend:**

| File | Action | Change |
|---|---|---|
| `server.py` | **MODIFY** | Add CORS middleware, field range validation, response field additions |

**Android:**

| File | Action | Change |
|---|---|---|
| `network/RetrofitClient.kt` | **MODIFY** | Replace hardcoded IP with `BuildConfig.SERVER_BASE_URL` |
| `ui/viewmodel/FinSightViewModel.kt` | **MODIFY** | Fix `recomputeAISubsystem()` data-feeding bug, fix `pocketMoneyPref` hardcode |
| `app/build.gradle.kts` | **MODIFY** | Add `SERVER_BASE_URL` BuildConfig field |
| `network/PredictResponse.kt` | **MODIFY** | Add `advice` and `persona_description` fields |

**Files to Delete:**
- `app/GeminiService.kt` (already handled in M6)
- `api/AIService.kt`, `api/AIRequest.kt`, `api/AIResponse.kt` (dead package)
- `FinSight_Ai_Server/train.py` (redundant script)
- `v3/components/` and `v3/utils/` (empty directories)
- `v3.zip` (binary artifact committed to source)

---

### Backend Changes

**`server.py` — Add CORS:**
```python
from fastapi.middleware.cors import CORSMiddleware
app.add_middleware(CORSMiddleware, allow_origins=["*"],
    allow_methods=["GET", "POST"], allow_headers=["*"])
```

**`server.py` — Add input range validation:**
- All cost fields: `Field(ge=0, le=1000)` via Pydantic
- `pocket_money`: `Field(ge=0, le=10000)`

**`server.py` — Expand response:**
```json
{
  "spending_class": "Medium",
  "future_spending": 145.50,
  "persona": "Balanced Spender",
  "advice": "Your spending is balanced. Monitor unnecessary expenses.",
  "persona_description": "You maintain a healthy balance..."
}
```

### Frontend Changes

**`RetrofitClient.kt`:**
- Replace `"http://172.20.10.2:8000/"` with `BuildConfig.SERVER_BASE_URL`
- Add `OkHttpClient` with 10s connection timeout, 30s read timeout
- Add `HttpLoggingInterceptor` (BODY level in debug, NONE in release)

**`FinSightViewModel.kt` — Fix `recomputeAISubsystem()`:**
```
BEFORE: kmeansFeatures = doubleArrayOf(0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, expensesTotal)

AFTER: Map actual transaction categories to food/transport/education/entertainment
       sub-totals and pass them to KMeansConfig and MLPConfig correctly.
       Also load pocketMoney from Firestore user profile instead of hardcoded 1500.0
```

**App-wide polish:**
- Add `Modifier.shimmer()` loading skeletons to all screens
- Add empty states with CTA to all screens
- Add `SnackbarHost` to main scaffold — all API errors show `Snackbar` instead of failing silently
- Remove `Screen.TestLocation` from navigation map (keep files, just remove route)

### API Changes
FastAPI `/predict` response gains `advice` and `persona_description` fields.
Android `PredictResponse.kt` updated to match.

### Database Changes
None.

---

### Testing Checklist

**Backend:**
- [ ] Server starts without errors
- [ ] `GET /health` returns 200 with all 3 models "loaded"
- [ ] `POST /predict` returns 200 with all 5 response fields
- [ ] CORS headers present in response
- [ ] Invalid field values (negative costs) return 422 validation error
- [ ] Server handles concurrent requests without crashing

**Android:**
- [ ] `SERVER_BASE_URL` correctly read from `BuildConfig`
- [ ] FastAPI prediction request succeeds from physical device
- [ ] AI Hub screen shows correct persona (not always "Balanced Spender")
- [ ] Network timeout shows `Snackbar` error (not crash)
- [ ] All dead files confirmed deleted from project
- [ ] `TestLocationScreen` no longer reachable through navigation
- [ ] App builds in release mode without warnings
- [ ] All screens show loading skeleton before data arrives
- [ ] All screens show empty state when no data exists
- [ ] Snackbar appears for all API errors (no silent failures)

---

## SUMMARY TABLE

```
MILESTONE  RISK    SCREENS AFFECTED              NEW FILES  MODIFIED FILES
──────────────────────────────────────────────────────────────────────────
M1   🟡 MED   All (theme)                    4           4
M2   🟡 MED   All (nav shell)               3           1
M3   🟢 LOW   Dashboard                      4           1
M4   🟢 LOW   Add Transaction (sheet)        2           2
M5   🟢 LOW   AI Hub                         4           1
M6   🔴 HIGH  AI Chat + Gemini               4           2
M7   🟡 MED   Analytics + Charts             5           2
M8   🟢 LOW   Transactions                   3           1
M9   🟢 LOW   Budget Planner                 3           1
M10  🟢 LOW   Savings Goals                  4           1
M11  🟡 MED   Auth + Onboarding              1           2
M12  🟢 LOW   Reports                        1           2
M13  🟢 LOW   Notifications                  1           1
M14  🟢 LOW   Profile                        2           1
M15  🟡 MED   All (polish) + Backend         0           6
──────────────────────────────────────────────────────────────────────────
TOTAL         15 milestones                  41 new      28 modified
```

> [!IMPORTANT]
> **Demo Minimum Viable Build — 5 milestones for maximum lecturer impact:**
> **M1 → M2 → M3 → M5 → M6**
> These 5 milestones alone will transform the app from a student project
> to a product that commands respect in a demo setting.

> [!TIP]
> Use the `/goal` slash command to run the implementation autonomously
> from start to finish without stopping between milestones.
