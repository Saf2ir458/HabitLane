# HabitLane Next-Gen Productivity & Retention Upgrade Plan

## 1. Brain-Dump Inbox & Inline Expandable Subtasks (Structured & Sunsama Inspired)
- **Unscheduled Brain-Dump Inbox**:
  - Support tasks with no assigned time (`isInbox = true` or nullable `startTime`) so users can capture thoughts and to-dos in 2 seconds without friction.
  - Add a clean, collapsible **"Inbox"** pill/drawer right above the Home timeline showing the count of unscheduled tasks, with a 1-tap **"Schedule to Today"** time-picker button to move an inbox item onto the daily timeline.
- **Inline Expandable Subtasks Checklist**:
  - Extend `TaskEntity` to store a list of structured `SubtaskItem(id, title, isCompleted)` items and add a subtask editor inside the Add/Edit Task sheet.
  - Render a compact subtask badge (e.g., `2/4 steps`) on timeline task cards that expands inline on tap to reveal interactive checkboxes—keeping the clean light-mode editorial aesthetic with warm orange (`#FF5500`) accents.

## 2. Focus Soundscapes & Task-Linked Pomodoro (Tiimo & Endel Inspired)
- **Built-in Offline Procedural Audio Engine**:
  - Build a zero-dependency `FocusSoundEngine` using Android's `AudioTrack` API to synthesize smooth, real-time ambient audio offline: **Warm Brown Noise**, **Gentle Rain**, **Deep Focus Binaural Hum (40Hz Gamma)**, and **Soft Pink Noise**.
  - Add a clean soundscape selector bar on the Focus screen with mute/volume toggle that automatically plays when the timer runs and pauses when the timer stops.
- **Task-Linked Focus Sessions**:
  - Add a **"Focusing on..."** selector pill above the Pomodoro ring allowing the user to pick any incomplete task or routine from today's schedule.
  - Track focused minutes per task (`focusedMinutes` on `TaskEntity`) and allow marking the linked task complete right from the Focus completion modal.

## 3. Medication Pill Inventory, Refill Alerts & 15m Snooze (Medisafe Inspired)
- **Cabinet Inventory & Auto-Decrement**:
  - Extend `CareProtocol` with optional inventory tracking: `remainingSupply` (e.g., `28` pills left) and `refillThreshold` (e.g., alert at `5` pills left).
  - Automatically decrement `remainingSupply` by 1 each time a dose is marked **Taken** (and increment if undone).
  - Display a subtle amber/orange **"Low Supply • 4 left"** refill badge on the Home Medication strip and inside the Care management sheet, plus a quick **"+ Restock"** button.
- **Smart 15-Minute Snooze**:
  - Add a **"Snooze 15m"** quick action alongside **"Take"** on due medication cards to reschedule an exact alarm 15 minutes forward for busy mornings.

## 4. Curated 1-Tap Routine Templates Library (Routinery Inspired)
- **Science-Backed Preset Library**:
  - Add a **"Browse Templates"** button in the Routines & Add Menu that opens a curated gallery of ready-to-use routines with pre-configured timed steps, icons, and categories:
    - *Morning Sunlight & Hydration* (Hydrate, Sunlight exposure, Plan Top-3, Stretch)
    - *ADHD Deep Work Ignition* (Clear desk, Fill water, Open single tab, 25m Sprint)
    - *Evening Digital Sunset* (Phone on charger, Dim lights, Prep tomorrow's clothes, Read 10 pages)
    - *Post-Work Decompression* (Shutdown ritual, 10m walk, Tidy workspace)
  - Tapping **"Add to My Routines"** lets the user pick their preferred start time and saves the full step-by-step routine into Room immediately.

## 5. Multi-Month HabitKit-Style Heatmap Grids (HabitKit Inspired)
- **Per-Habit & Medication Tile Grids**:
  - Upgrade the **Insights** screen with dedicated **Habit Consistency Grids**—rendering a sleek multi-month tile matrix (12 weeks / 84 days of rounded micro-squares) for each active Routine, Daily Habit, and Medication protocol.
  - Color-code tiles using crisp warm-orange intensity levels and show each item's current streak, completion rate, and total completions.

## 6. Glanceable Android Home Screen Widget
- **Native AppWidgetProvider (`HabitLaneWidgetProvider`)**:
  - Create a clean, light-themed Android Home Screen Widget (`res/xml/habit_lane_widget_info.xml` + RemoteViews layout) styled with HabitLane's signature warm cream card surface and `#FF5500` orange accents.
  - Displays:
    - Today's date, current streak, and daily completion percentage.
    - **Up Next** timeline task or routine block with time range.
    - **Due Medications** count and **Top-3 Focus** status, with direct tap-to-open into HabitLane.
  - Automatically refreshes whenever tasks, routines, or medications are toggled in the app.
