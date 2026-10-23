# HabitLane Retention & Momentum Upgrade

Transform HabitLane from a static checklist into a long-term daily companion that beats the "1-week Todoist/TickTick boredom cliff" through an architectural **XP & Leveling Engine**, **3-Day Streak Shields**, **Morning Top-3 & Evening Shutdown Rituals**, an **Interactive Live Routine Player**, and a dedicated **Insights & Milestones Tab**.

## User Review & Critical Decisions

> [!IMPORTANT]
> The following product decisions incorporate your preferences to maximize daily engagement and multi-month retention—even when a user misses 2–3 days.

- **Confirmed Decision 1 — XP, Leveling Tiers & 3-Day Grace Shields**: Every completed action awards XP (Tasks: `+15–25 XP`, Habits: `+20 XP`, Routines: `+40 XP`, Focus Sprints: `+30 XP`, Daily Rituals: `+35 XP`). Users level up through architectural ranks (*Initiate → Builder → Architect → Vanguard → Luminary → Apex*) and automatically earn **Streak Shields** (up to 3 stored shields) that protect their streak and XP multiplier if they take 2–3 days off.
- **Confirmed Decision 2 — Morning Top-3 & Evening Review Rituals**: A compact ritual banner on the Home screen adapts to the time of day—guiding users to lock in their **Top 3 Priorities** in the morning and complete a **60-Second Evening Shutdown** (mood/energy reflection + 1-tap rollover + bonus XP chest) at night.
- **Confirmed Decision 3 — Interactive Step-by-Step Live Routine Player**: Routines upgrade from static lists to a guided **Live Player** with per-step circular countdown timers, tactile sound/haptic transitions, and a celebratory XP summary upon completion.
- **Confirmed Decision 4 — Dedicated Insights Tab in Bottom Navigation**: A new **Insights** tab in the floating bottom bar houses the user's Level & XP progression, Daily Quests, Weekly/Monthly completion & focus charts, a 12-week Consistency Heatmap, and unlockable Milestone Badges.

---

## 1. Overview & Core Concept

- **What It Does**: Combines Linear/Apple-grade minimalism with a deeply rewarding progression loop so checking off tasks feels tangibly different in Week 8 than it does on Day 1.
- **Target Audience / Persona**: Users who have tried Todoist or TickTick for a week and quit because static task lists feel repetitive, unrewarding, or punishing after a 2–3 day break.
- **Key Value**:
  1. **Immediate Dopamine**: Instant XP gain animations, daily micro-quests, and level-up milestones make every task check-off satisfying.
  2. **Zero-Guilt Comebacks**: Up to 3 banked **Streak Shields** absorb 2–3 missed days automatically, plus a *"Phoenix Comeback"* bonus when returning.
  3. **Compounding Identity**: A dedicated **Insights** hub builds a visual record of consistency, focus hours, and unlocked badges that users never want to abandon.

---

## 2. User Experience & Visual Design

- **Key User Flows**:
  1. **Home Momentum Header & Ritual Loop**:
     - Alongside the greeting, a compact **Level & XP Pill** (`LVL 3 • 420 XP`) and **Streak Shield indicator** (`🔥 5d • 🛡️ 2`) show live progression.
     - **Morning Mode**: Displays the **Morning Top-3 Kickoff** card allowing the user to star up to 3 tasks as today's non-negotiable Must-Wins (`+25 XP` for locking in the plan; `+50 XP` bonus when all 3 are completed).
     - **Evening Mode**: Displays the **Evening Wind-Down Ritual** sheet where the user rates their day's flow (Calm, Productive, Stretched, Recharging), rolls over any remaining tasks in one tap, and claims their `+40 XP` Daily Wrap-Up reward.
  2. **Interactive Live Routine Player**:
     - Tapping **Start Live Routine** inside any routine opens an interactive guided player card at the top of the screen: large countdown timer for the active step, *Pause / +1m / Complete Step* controls, auto-advance to the next step with audio chime, and a `+40 XP` completion celebration.
  3. **Dedicated Insights Tab**:
     - **Rank & XP Progress Card**: Shows current rank title, animated XP bar to next level, Momentum Multiplier (`1.5x XP`), and active Streak Shields (`🛡️ 3/3 days protected`).
     - **Daily Quests Strip**: 3 rotating daily objectives (e.g., *"Complete 2 Tasks"*, *"Finish 1 Routine"*, *"Lock In Morning Top-3"*) with instant XP claim states.
     - **Weekly / Monthly Analytics**: Interactive toggle between `[7 DAYS]` and `[30 DAYS]` showing a sleek bar chart of daily XP & completions, focus minutes logged, and completion rate.
     - **Consistency Heatmap**: A 12-week GitHub-inspired contribution grid rendered in emerald and indigo intensity levels, visually highlighting active days and shield-protected grace days.
     - **Milestone Badges Vault**: 8 unlockable achievement badges (e.g., *First Flow*, *Top-3 Sniper*, *Routine Architect*, *Deep Focus*, *Shield Bearer*, *Phoenix Comeback*, *7-Day Vanguard*, *Centurion 1000 XP*) with progress indicators.

- **Visual Identity & Theme**:
  - **Aesthetic Direction**: Strict Monochromatic Luxury (Linear / Apple Fitness+ precision) — gamification is presented as sleek telemetry and architectural rank badges rather than cartoonish clutter.
  - **Color Palette & Mood**:
    - Dark Mode: `#090A0F` Obsidian canvas, `#12141A` tonal surfaces, `5%` white hairline borders.
    - Light Mode: `#F8FAFC` Alabaster canvas, `#FFFFFF` pure white surfaces, `#E2E8F0` hairline dividers.
    - Accents: Electric Royal Indigo (`#4F46E5`) for XP bars, level badges, and primary CTAs; Vivid Emerald (`#10B981`) for completed checkmarks and heatmap peaks; Amber Gold (`#F59E0B`) for Streak Flames and Milestone unlocks; Clean Cyan (`#38BDF8`) for Streak Shields.
  - **Interactive Feedback & Motion**: Spring-animated XP progress bars, haptic + audio chime on step/quest completion, and smooth tab transitions.

---

## 3. Key Product Decisions & Trade-Offs

- **Decision 1: Streak Shields & Comeback Bonus vs. Strict Streak Reset**
  - *Chosen Approach*: Users earn 1 Streak Shield every 150 XP (max 3 shields). If a user misses 1–3 days, shields automatically Freeze the streak instead of resetting it to 0, and returning after a gap grants a "+30 XP Comeback Boost".
  - *Why*: Eliminates the #1 cause of week-2 churn in Todoist and TickTick, where a busy weekend ruins a streak and makes the user quit.
  - *Alternatives Considered*: Strict daily streaks (too punishing) or removing streaks altogether (reduces daily urgency).

- **Decision 2: Reactive Gamification Ledger in UserPreferences + Room**
  - *Chosen Approach*: Store XP, level progress, shields, daily Top-3 task IDs, evening reflection logs, and unlocked badge states reactively through `UserPreferencesManager` combined with live Room DAO flows (`TaskDao`, `HabitLogDao`, `RoutineStepDao`, `FocusSessionDao`).
  - *Why*: Instant zero-latency updates across Home, Routines, Focus, and Insights tabs while keeping full offline durability and compatibility with the "Reset & Wipe All Data" action.

---

## 4. Technical Architecture & Data Strategy *(Technical Reference)*

- **Architecture & Component Diagram**:

```
┌────────────────────────────────────────────────────────────────────────────┐
│                        HabitLane UI Layer (Compose)                        │
├──────────────┬──────────────┬──────────────┬───────────────┬───────────────┤
│  HomeScreen  │ TasksScreen  │RoutinesScreen│CalendarScreen │InsightsScreen │
│  • XP Pill   │ • Priority   │ • Live Step  │ • Day/Week/Mo │ • Level & XP  │
│  • Top-3 Card│   XP Badges  │   Player     │   Views       │ • Daily Quests│
│  • Evening   │              │ • Step Timer │               │ • 7d/30d Chart│
│    Ritual    │              │              │               │ • Heatmap     │
│              │              │              │               │ • Badges Vault│
└──────┬───────┴──────┬───────┴──────┬───────┴───────┬───────┴───────┬───────┘
       │              │              │               │               │
       ▼              ▼              ▼               ▼               ▼
┌────────────────────────────────────────────────────────────────────────────┐
│                   ViewModels & Gamification Momentum Engine                │
│  • Computes Level, XP, Multiplier, Daily Quests & Unlocked Badges          │
│  • Manages 3-Day Streak Shields & Automatic Grace Day Protection           │
│  • Orchestrates Morning Top-3 Selection & Evening Shutdown Ritual          │
└────────────────────────────────────┬───────────────────────────────────────┘
                                     │
                                     ▼
┌────────────────────────────────────────────────────────────────────────────┐
│              Local Persistence Layer (Room + UserPreferences)              │
│  • Room DAOs: Tasks, Habits, HabitLogs, Routines, RoutineSteps, Focus      │
│  • UserPreferencesManager: XP, Shields, Top-3 IDs, Ritual & History Logs   │
└────────────────────────────────────────────────────────────────────────────┘
```

- **Data Model & State**:
  - **XP & Level State**: `totalXp`, `currentLevel`, `levelTitle`, `xpIntoCurrentLevel`, `xpNeededForNextLevel`, `streakDays`, `streakShields` (`0..3`), `activeMultiplier`.
  - **Daily Ritual State**: `topThreeTaskIds` (up to 3 task IDs chosen for today), `morningPlanCompletedToday`, `eveningReviewCompletedToday`, `dailyMoodRating`.
  - **Live Routine Player State**: `isLivePlayerActive`, `activeStepIndex`, `remainingStepSeconds`, `isStepTimerRunning`.
  - **Insights & Analytics State**: `selectedAnalyticsRange` (`WEEK` vs `MONTH`), `dailyActivityPoints` (7-day and 30-day series), `heatmapDays` (84 days of intensity `0..4` + shield status), `dailyQuests`, and `milestones` (locked/unlocked status + progress fraction).

- **Interactive Component & State Mapping**:
  - Checking off any Task, Habit, or Routine Step triggers `awardXp(...)` in `UserPreferencesManager`, incrementing `totalXp`, recording today's activity in the daily history ledger, and re-evaluating unlocked badges and Streak Shields.
  - Selecting tasks in the **Morning Top-3 Sheet** pins a `★ Top 3` badge onto those rows in `HomeScreen` and awards `+50 XP` automatically when the 3rd starred task is checked off.
  - Completing the **Evening Review Sheet** saves the user's daily reflection, rolls over unfinished tasks to tomorrow in Room, and awards `+40 XP`.
  - Starting the **Live Routine Player** in `RoutineDetailScreen` runs a coroutine countdown timer for the active `RoutineStep`, allowing 1-tap step completion that marks the `RoutineStep` complete in Room and advances to the next step.
