# Deep Work Android App — Technical Design Document (Architecture + Tech Doc)

**Version:** V2.0 (supersedes `architecture.md` V1.0 — same file, expanded in place)
**Status:** Draft — ready to hand to coding agents, with open items listed in Section 15
**Source-of-truth chain:** `prd.md` (V2.3) → `user_journey_map.md` → this document.
Platform evidence comes from `feasibility_conclusion.md` (2026-09-26).
**Audience:** the developer and AI coding agents (Codex / Claude Code) building the product.

**What changed from V1.0:** blocking mechanism is now the confirmed
`AccessibilityService` (not an assumption); Quick Block no longer shares
Quit Friction (client resolved: no exit flow); single Gradle module instead
of many; WorkManager dropped; protection health is now an event timeline
instead of heartbeat continuity; stack choices now carry written rationale.

---

## 1. Purpose & How To Use This Document

This document defines *how* the MVP in PRD Section 7.1 is built: stack,
code structure, data schema, platform integration, state machines, and
the rules that keep the product honest. It does not repeat product
decisions — it references them by PRD section.

- Product behavior questions → `prd.md`. User-path questions → `user_journey_map.md`.
- "How is this built / where does this code go" → this document.
- Build *order* and task slicing → the Module-wise Breakdown (separate file, written after this).
- Where this document and the PRD disagree, the PRD wins; raise it as a PRD delta (Section 16).

**Scope note:** the tech stack below is our proposal. The client only
mandates outcomes (offline, private, reliable, Play-compliant, honest).

---

## 2. Non-Negotiable Engineering Rules

Coding agents must treat these as hard constraints. Violating any of them
is a bug even if the feature "works".

1. **Never read window content.** The Accessibility service consumes package/window-change events only. No `getRootInActiveWindow()`, no node traversal, no logging of text, notification content, or input. (PRD 9.2 data-minimization boundary.)
2. **No network.** No `INTERNET` permission, no HTTP client, no analytics/crash SDK in the MVP without an explicit decision (Open Decision D-4).
3. **Never claim protection that isn't confirmed.** Protection state comes only from real signals (service-connected, permission checks). Never default to "protected". (PRD 15.)
4. **Never overcount protected time.** When unsure, count less. (Section 11.)
5. **Platform code lives behind interfaces** (`BlockingController`, `NotificationController`, `PermissionChecker`, `Clock`). Domain and UI never import `android.accessibilityservice.*` or `NotificationManager` directly.
6. **The enforcement hot path never touches disk.** The Accessibility callback reads an in-memory snapshot only (Section 8.2).
7. **Persist before acting.** Write intended protection state to Room *before* starting protection; write every state transition immediately, never batched. (Journey map: sessions never silently reset.)
8. **Time is measured with `elapsedRealtime` within a boot, wall-clock only for display/day-bucketing/cross-reboot fallback.** (Section 6.4.)
9. **Never block the app itself, Android Settings, the dialer/emergency apps, or system UI.** They are excluded from the picker and from enforcement. (Section 8.2.)
10. **Copy never promises unbreakable blocking.** Use "focus support", never "impossible to bypass". (PRD 9.2.)
11. **No feature outside the MVP list** (PRD 7.1) without a PRD change. V1-full-scope and V2 items (PRD 7.2/7.3) are not built.

---

## 3. Decisions Log

| ID | Decision | Alternatives considered | Why | Revisit if |
|---|---|---|---|---|
| A-1 | App blocking via `AccessibilityService` + `GLOBAL_ACTION_HOME` | `UsageStatsManager` polling + overlay | Spike: overlay path detected late/inconsistently on modern devices; Accessibility passed all lifecycle tests on 5 OEM brands | Play rejects the declaration; AAPM adoption grows; new evidence |
| A-2 | Notification protection via DND policy access | `NotificationListenerService` cancelling notifications | Spike-validated; messages stay in the shade; less invasive (no notification content access) | DND filter proves unreliable on Xiaomi/POCO |
| A-3 | Single Gradle module, package-by-feature with layer sub-packages | Multi-module (`:core`, `:feature:*`) | Solo dev new to Android + AI agents: multi-module adds Gradle/config overhead with no MVP benefit. Interfaces keep boundaries clean so we can split later | Build times hurt; second developer joins |
| A-4 | Health = event timeline (state transitions), heartbeat is diagnostic only | Heartbeat-continuity as health | Spike: Doze delays heartbeats while blocking still worked; gaps ≠ failure | — |
| A-5 | Quit Friction is Deep-Work-only | Shared with Quick Block | Client resolved Quick Block: no exit flow | Client reverses |
| A-6 | No WorkManager | WorkManager for periodic checks | Min 15-min interval and Doze-deferred; useless for 30 s health. Foreground service + boot receiver cover the need | A background sync feature appears |
| A-7 | Room for sessions/blocks/logs; DataStore for settings | SQLDelight, plain SharedPreferences | Room: mature, testable, Kotlin Flow support, fits AI-agent familiarity | — |
| A-8 | Jetpack Compose UI with a custom monochrome theme | XML views | Minimal typography-led design (PRD 16) needs little chrome; less boilerplate; slide-to-block is easy as a custom composable | — |
| A-9 | Hilt for DI | Koin, manual DI | Compile-time graph, first-class Android lifecycle scopes, supports `@AndroidEntryPoint` on services | — |
| A-10 | `minSdk` **locked**: 30 (D-1) | 26 | Every spike result is from Android 11–16 devices; below that is untested | Client wants wider reach and accepts untested range |

---

## 4. Tech Stack & Platform Targets

| Concern | Choice | Notes |
|---|---|---|
| Language | Kotlin (latest stable) | Coroutines for all async |
| UI | Jetpack Compose + Material 3 as a base, fully custom dark/monochrome theme | No dynamic color; high-contrast tokens (PRD 16) |
| Navigation | Navigation Compose, 4-tab bottom bar | Tabs: Focus, Block, History, Profile (PRD 17) |
| State | `ViewModel` + `StateFlow`, unidirectional data flow | `SavedStateHandle` for process-death-safe UI state |
| DI | Hilt | |
| Local DB | Room (SQLite) | Schema in Section 7; export schemas to VCS for migrations |
| Settings | Preferences DataStore | Section 7.3 |
| Async | Kotlin Coroutines + Flow | |
| Time | `java.time` behind a `Clock` interface | Native at `minSdk` ≥ 26 (no desugaring needed) |
| Background | Foreground service + Accessibility service + boot receiver | Section 8 |
| Build | Gradle Kotlin DSL + version catalog (`libs.versions.toml`) | |
| Testing | JUnit4, MockK, Turbine, Room in-memory, Compose UI tests | Section 14 |
| Not used (deliberately) | Retrofit/OkHttp, WorkManager, Firebase/analytics/crash SDKs, `QUERY_ALL_PACKAGES`, `PACKAGE_USAGE_STATS`, overlay permission | Each removed a privacy, policy, or reliability risk |

**SDK levels (proposal — needs decision D-1):**
- `compileSdk`: latest stable installed in Android Studio (Android SDK Platform API 37 was offered in setup).
- `targetSdk`: latest stable at build time; re-check Google Play's target-API requirement at submission.
- `minSdk`: **30, locked (D-1)** — oldest tested device is Android 11. `26` is possible but everything below 30 is untested.
- Gate newer APIs with `Build.VERSION.SDK_INT` checks: `POST_NOTIFICATIONS` (33+), foreground-service types (34+), and Advanced Protection detection (36+).
- `applicationId` is a placeholder (`com.deepwork.app`) until the client confirms it; **it cannot be changed after Play publishing.**

---

## 5. Code Structure

Single Gradle module `:app`. Package-by-feature; each feature has
`ui/` (Compose + ViewModel), and shares `domain/` + `data/` layers.

```
com.deepwork.app
├── DeepWorkApplication.kt          — Hilt entry, notification channels
├── MainActivity.kt                 — single-activity Compose host
├── navigation/                     — NavGraph, bottom-bar routes
├── core/
│   ├── ui/theme/                   — colors, typography, spacing tokens (monochrome)
│   ├── ui/components/              — SlideToConfirm, TypedPhraseField, CountdownRing…
│   ├── time/                       — Clock interface + SystemClock impl (+ FakeClock in tests)
│   └── common/                     — Result types, dispatchers, extensions
├── domain/
│   ├── model/                      — Session, QuickBlock, ProtectionHealth, IntegrityState…
│   ├── repository/                 — interfaces (SessionRepository, BlockRepository, …)
│   ├── session/                    — SessionStateMachine, SessionRecovery
│   ├── protection/                 — HealthTimeline, IntegrityCalculator, ProtectionCoordinator
│   └── usecase/                    — one class per action (StartSession, QuitSession, …)
├── data/
│   ├── local/db/                   — AppDatabase, entities, DAOs, converters, migrations
│   ├── local/prefs/                — SettingsDataStore
│   └── repository/                 — Room/DataStore-backed implementations
├── platform/                       — everything that touches Android system APIs
│   ├── accessibility/              — DeepWorkAccessibilityService, config, EnforcementSnapshot
│   ├── notification/               — DndNotificationController, channel helpers
│   ├── service/                    — ProtectionForegroundService
│   ├── boot/                       — BootReceiver (+ package-replaced)
│   ├── permission/                 — PermissionChecker, ConsentStore, AdvancedProtectionDetector
│   ├── oem/                        — ManufacturerDetector, OemGuidanceProvider
│   ├── apps/                       — InstalledAppsProvider (launcher-app picker source)
│   └── diagnostics/                — DiagnosticLogger, LogExporter
└── feature/
    ├── focus/                      — start setup, active session, completion
    ├── quitfriction/               — reason → typed phrase → countdown (Deep Work only)
    ├── reflection/                 — post-session reflection
    ├── block/                      — blocklist management + Quick Block
    ├── history/                    — sessions list, reports, streak
    ├── profile/                    — settings, data view/delete, diagnostics export
    └── onboarding/                 — Accessibility disclosure/consent, permission repair, OEM guidance
```

**Layer rules:**
- `feature/*` → may import `domain/*`, `core/*`. Never `platform/*` or `data/*` directly.
- `domain/*` → pure Kotlin, no `android.*` imports (so it is unit-testable on the JVM).
- `data/*` and `platform/*` implement `domain` interfaces and are bound in Hilt modules.
- `platform/*` classes that are Android components (services/receivers) get their dependencies via Hilt `@AndroidEntryPoint`.

---

## 6. Domain Model & State Machines

### 6.1 Session status (PRD 9.1, journey map Section 8)

Status is *what happened to the session*; goal outcome is *what the user reports*. They are separate fields.

```
NOT_STARTED ──start──▶ ACTIVE ──time elapsed──▶ COMPLETED
                         │ ▲
        protection lost  │ │ protection re-confirmed
        / process killed ▼ │
                      INTERRUPTED ──time elapsed──▶ COMPLETED*
                         │
        quit friction ok ▼ (from ACTIVE or INTERRUPTED)
                        QUIT
```

- `INTERRUPTED` is a **transient** state while the session is still running but protection cannot be confirmed. The wall-clock commitment keeps ticking — the user's promise doesn't pause because the phone had a problem.
- `COMPLETED*`: a session that ran to its planned end after being interrupted is still `COMPLETED`; its `integrityState` becomes `partially_protected`/`protection_unavailable`.
- `INTERRUPTED_RECOVERED` (final status, from PRD Section 10 `interrupted/recovered`): used only when the app **could not observe** a meaningful part of the session (e.g. phone off, process killed with no recovery before the planned end). Counting rules for this status are Open Decision D-3.
- Only `ACTIVE`/`INTERRUPTED` sessions are "live". At most **one live Deep Work session** at a time.
- `reflectionPending` = `goalOutcome == null` and status ∈ {COMPLETED, QUIT, INTERRUPTED_RECOVERED}. If the user dismisses reflection, it re-prompts on next app open (Open Decision D-7 confirms skip behavior).

### 6.2 Quick Block lifecycle (PRD 9.3)

A Quick Block starts immediately on slide-to-block (there is no scheduled state).

```
ACTIVE ──endsAt reached──▶ EXPIRED      (no other exit; no early cancel — client decision)
```

- Never creates a `SessionEntity`; never appears in Focus History.
- Multiple Quick Blocks may be live at a time. Each keeps its own selected-app
  snapshot and expiry. A Quick Block may overlap with a Deep Work session, and
  a package shared by several Quick Blocks remains blocked until the last
  applicable Quick Block expires.
- Expiry is evaluated against the clock at enforcement time, so blocking stops correctly even if no service is alive to "finish" the block. A finalize step runs at next opportunity (service tick or app launch).
- Force-stop ends protection (Android behavior). No UI makes this discoverable.

### 6.3 Protection health (post-spike vocabulary)

Two separate mechanisms are tracked, each with its own health:

```kotlin
enum class ProtectionHealth { ACTIVE, DEGRADED, UNAVAILABLE }

enum class HealthReason {
    OK, ACCESSIBILITY_DISABLED, ACCESSIBILITY_NOT_CONNECTED, CONSENT_MISSING,
    ADVANCED_PROTECTION_ENABLED, DND_ACCESS_MISSING, DND_FILTER_CHANGED_BY_USER,
    FOREGROUND_SERVICE_NOT_RUNNING, POST_NOTIFICATIONS_DENIED, PROCESS_RESTARTED
}
```

| Mechanism | ACTIVE when | UNAVAILABLE when | DEGRADED when |
|---|---|---|---|
| App blocking | Consent recorded **and** Accessibility service enabled **and** connected signal received **and** foreground-notification permission granted when required | Any required signal fails. When AAPM is enabled *and* the service is no longer enabled or connected, use `ADVANCED_PROTECTION_ENABLED` as the reason. AAPM alone does not make blocking unavailable. | Blocking works but a known risk factor exists (e.g. foreground service not running, so health can't be monitored) |
| Notification protection (only if the user enabled it) | DND access granted and our filter is set | Access missing | Filter was changed by the user mid-protection |

Rules:
- Accessibility **state is the source of truth for blocking capability**. Heartbeat gaps are never a failure signal (Doze delays them — observed on vivo and OPPO).
- Only `ACTIVE` time counts as protected (Section 11). `DEGRADED` is deliberately conservative; exact `DEGRADED` triggers get refined with real data (fast follow).
- Standard Android battery-exemption status and OEM background toggles are **advisory inputs to onboarding, not health inputs.** Vivo reported `isIgnoringBatteryOptimizations() == false` while its OEM toggle was on and blocking worked — so that check must never flip health by itself.

### 6.4 Timekeeping

- On session/block start persist: `startedAtEpochMs` (wall), `startedAtElapsedRealtimeMs`, `zoneId`, and a boot identifier (e.g. `Settings.Global.BOOT_COUNT` where available).
- Within the same boot: remaining time = planned − (`elapsedRealtime` now − `startedAtElapsedRealtimeMs`). Immune to the user changing the system clock.
- After a reboot (boot id differs): fall back to wall-clock; if `now < startedAt` or the delta looks implausible, flag `clockAnomaly` on the record and treat the session as `INTERRUPTED_RECOVERED`.
- Day-bucketing for History/streak uses the **stored `zoneId`** so travel or a time-zone change doesn't split or merge days.
- Listen for `ACTION_TIME_CHANGED` / `ACTION_TIMEZONE_CHANGED` only to log a diagnostic event — correctness comes from the rules above.

---

## 7. Data Layer

### 7.1 Room entities

```kotlin
@Entity(tableName = "session", indices = [Index("startedAtEpochMs"), Index("status")])
data class SessionEntity(
    @PrimaryKey val id: String,                    // UUID
    val createdAt: Long,
    val startedAtEpochMs: Long,
    val startedAtElapsedRealtimeMs: Long,
    val bootId: Int?,
    val zoneId: String,
    val plannedDurationMs: Long,
    val endedAtEpochMs: Long?,
    val actualDurationMs: Long?,
    val status: SessionStatus,                     // ACTIVE | INTERRUPTED | COMPLETED | QUIT | INTERRUPTED_RECOVERED
    val goal: String,
    val goalOutcome: GoalOutcome?,                 // ACCOMPLISHED | PARTIAL | NOT_ACCOMPLISHED
    val distractionBucket: DistractionBucket?,     // ZERO | ONE | TWO_THREE | FOUR_PLUS  (self-reported)
    val distractionCategories: List<String>,       // converter → JSON
    val quitReason: String?,
    val blockedApps: List<String>,                 // snapshot of packages chosen for THIS session
    val notificationProtectionEnabled: Boolean,
    val priorInterruptionFilter: Int?,             // for DND restore after crash
    val blockedAttemptCount: Int,                  // cached count of BlockAttemptEntity rows
    val integrityState: IntegrityState,            // PROTECTED | PARTIALLY_PROTECTED | PROTECTION_UNAVAILABLE
    val protectedDurationMs: Long,
    val clockAnomaly: Boolean
)

@Entity(tableName = "quick_block")
data class QuickBlockEntity(
    @PrimaryKey val id: String,
    val startedAtEpochMs: Long,
    val startedAtElapsedRealtimeMs: Long,
    val bootId: Int?,
    val durationMs: Long,
    val endsAtEpochMs: Long,
    val blockedApps: List<String>,                 // app blocking only — no notification protection (PRD 9.3)
    val finalizedAtEpochMs: Long?                  // set when expiry is processed
)

@Entity(tableName = "saved_block_app")            // the single saved blocklist (PRD 7.1 #2)
data class SavedBlockAppEntity(@PrimaryKey val packageName: String, val addedAt: Long)

@Entity(tableName = "health_event",
        indices = [Index("ownerId"), Index("timestampEpochMs")])
data class HealthEventEntity(                      // the protection timeline (Section 11)
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val ownerId: String,                           // sessionId or quickBlockId
    val ownerType: OwnerType,                      // SESSION | QUICK_BLOCK
    val mechanism: Mechanism,                      // APP_BLOCKING | NOTIFICATION
    val health: ProtectionHealth,
    val reason: HealthReason,
    val timestampEpochMs: Long,
    val elapsedRealtimeMs: Long
)

@Entity(tableName = "block_attempt",
        indices = [Index("ownerId"), Index("timestampEpochMs")])
data class BlockAttemptEntity(                     // feeds "Distraction Attempts Blocked"
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val ownerId: String,
    val ownerType: OwnerType,
    val packageName: String,
    val timestampEpochMs: Long,
    val redirectSucceeded: Boolean
)

@Entity(tableName = "diagnostic_event", indices = [Index("timestampEpochMs")])
data class DiagnosticEventEntity(                  // local support log (Section 8.9)
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestampEpochMs: Long,
    val eventType: String,
    val detail: String?
)
```

Notes:
- `distractionBucket` (what the user *felt*, 0/1/2–3/4+) and `blockedAttemptCount` (what the app *counted*) are different numbers and must never be merged. Reports show attempts; reflection shows the self-report.
- `protectedDurationMs` and `integrityState` are **computed by `IntegrityCalculator` from `health_event` rows** when a session ends — never written by UI code (PRD Section 10).
- Room `TypeConverters` for `List<String>` (JSON) and enums (stored by name).
- Export Room schema JSON to the repo; every schema change ships with a tested `Migration`. No destructive-migration fallback in release builds.

### 7.2 Key queries (History / Reports, PRD 9.7)

- Sessions in range, newest first (History list).
- `SUM(actualDurationMs)` by status filter → Focused Time (**which statuses count = Open Decision D-3**).
- `SUM(protectedDurationMs)` → Protected Time.
- `SUM(blockedAttemptCount)`, `COUNT(*) GROUP BY goalOutcome`, `AVG(actualDurationMs)`.
- Week/month comparison = same aggregates over two adjacent ranges; MVP shows direction only ("up from last week"). Percentages are V1-full-scope (PRD 7.2) — the data already supports them, so no schema change later.
- Streak: distinct local dates (using each row's `zoneId`) with ≥1 qualifying session; current = consecutive run ending today/yesterday, longest = max run. Qualifying rule = Open Decision D-3.

### 7.3 DataStore (Preferences)

| Key | Type | Default | PRD ref |
|---|---|---|---|
| `user_name` | String? | null | 9.9 |
| `theme_mode` | enum (DARK default, SYSTEM) | DARK | 9.9/16 |
| `default_duration_min` | Int | 50 (placeholder — confirm) | 9.9 |
| `default_goal_behavior` | enum | ask each time | 9.9 |
| `daily_target_min` | Int? | **null (off)** | 9.9 |
| `notification_protection_default` | Boolean | false | 9.4/9.9 |
| `quick_block_default_duration_min` | Int | 60 | 9.3/9.9 |
| `accessibility_consent_at` | Long? | null | 13 |
| `accessibility_disclosure_version` | Int | 0 | 13 (re-prompt if copy changes) |
| `oem_guidance_acknowledged` | Boolean | false | 12 (user-attested, not verifiable) |
| `onboarding_completed` | Boolean | false | — |

### 7.4 Retention, export, delete

- `diagnostic_event` is a **ring buffer** (cap by rows/days, e.g. last ~5,000 rows or 7 days — tune in build). Heartbeats (30 s while protection is live) are the bulk of it.
- Session/quick-block/health/attempt rows are kept until the user deletes data.
- "Delete data" (PRD 9.9) = real deletion of all tables + DataStore + cancelling any active protection. There are no accounts in the MVP, so "delete account" = delete data.
- Diagnostics export = user-initiated text file via `FileProvider` + share sheet. Never uploaded automatically.

---

## 8. Platform Integration

### 8.1 Interfaces (domain-facing contracts)

```kotlin
data class ProtectionOwner(val id: String, val type: OwnerType)   // a Deep Work session or a Quick Block

interface BlockingController {
    /** Declare which packages must be blocked and until when. Persisted first, then applied. */
    suspend fun startProtecting(owner: ProtectionOwner, packages: Set<String>, endsAtElapsedMs: Long)
    suspend fun stopProtecting(owner: ProtectionOwner)
    val health: Flow<HealthSnapshot>              // ACTIVE / DEGRADED / UNAVAILABLE + reason
    val attempts: Flow<BlockAttempt>              // each redirect performed
}

interface NotificationController {
    suspend fun enable(owner: ProtectionOwner)    // captures prior filter, sets ours
    suspend fun restore(owner: ProtectionOwner)   // restores only if still our filter
    val health: Flow<HealthSnapshot>
}

interface PermissionChecker {                     // pure reads; no side effects
    fun accessibilityEnabledInSettings(): Boolean
    fun accessibilityConnected(): Boolean         // service-connected signal
    fun dndAccessGranted(): Boolean
    fun postNotificationsGranted(): Boolean
    fun advancedProtectionEnabled(): Boolean      // Section 8.7
    fun ignoringBatteryOptimizations(): Boolean   // advisory only
}
```

`AccessibilityBlockingController` and `DndNotificationController` are the
production implementations. Fakes implement the same interfaces for tests.

### 8.2 Accessibility service (app blocking)

**Manifest / config**
- Declare `DeepWorkAccessibilityService` with `android:permission="android.permission.BIND_ACCESSIBILITY_SERVICE"` and an `accessibility_service_config.xml`.
- `android:isAccessibilityTool` must be **absent or false** — we are not an accessibility tool and must not claim to be (Play policy; also what AAPM keys off).
- Config: `accessibilityEventTypes="typeWindowStateChanged"`, `canRetrieveWindowContent="false"`, `notificationTimeout` small, no `flagRetrieveInteractiveWindows` unless verification (V-2) proves it necessary.
- **Verification V-2:** the spike listened to `TYPE_WINDOWS_CHANGED` as well. That event generally requires interactive-window retrieval, which pulls in window-content capability and heavier Play scrutiny. Check what the prototype's manifest actually declared. If `TYPE_WINDOW_STATE_CHANGED` alone passes the same tests (including split-screen and PiP, Section 14.3), ship with that alone.
- Service description string must match the disclosure copy (PRD 9.2).

**Enforcement snapshot (hot path stays off disk — Rule 6)**

```kotlin
data class EnforcementSnapshot(
    val blockedPackages: Set<String>,             // union of live session + live quick block
    val ownersByPackage: Map<String, ProtectionOwner>, // session wins; otherwise the latest Quick Block expiry wins
    val endsAtElapsedMs: Long                     // max end among owners; per-owner checked too
)
// @Volatile in-memory holder, updated by a coroutine collecting Room flows.
```

Multiple live Quick Blocks may include the same package. blockedPackages
is their union. For interruption copy and attempt attribution,
ownersByPackage selects a live Deep Work session first; otherwise it
selects the Quick Block with the furthest expiry, so its displayed end
time remains truthful. The package remains blocked by every applicable
owner until the final owner expires.

**Event handling algorithm**
1. `onAccessibilityEvent`: read only `event.packageName` (nullable → ignore).
2. Skip if the package is our own app, system UI, launchers, IME/keyboard windows, Settings, dialer/emergency (self-exclusion list — Rule 9).
3. Skip if package ∉ `snapshot.blockedPackages` or the owner's window has expired (compare `SystemClock.elapsedRealtime()`; fallback to wall-clock after reboot).
4. Debounce: ignore repeat events for the same package within a short window (e.g. ~1–2 s, tune in build) so one launch = one attempt.
5. `performGlobalAction(GLOBAL_ACTION_HOME)`; record `BlockAttempt(redirectSucceeded = result)` asynchronously; log `APP_DETECTED` then `BLOCK_ENFORCED` / `BLOCK_ENFORCEMENT_FAILED`.
6. Show the interruption screen (redirect-then-show, PRD 9.2) — see below.

**Interruption screen (PRD 9.2 copy: "Your attention is protected…")**
- After the Home redirect, start `InterruptionActivity` (translucent/themed, minimal, one button to return to work).
- **Verification V-1 (do this first in the build):** the spike proved detection + redirect, not the follow-up screen. Android restricts activities started from the background. Confirm on the tested OEM devices that launching from the Accessibility callback works. If it doesn't, fallback options in order: full-screen-intent notification from the foreground service; a brief in-service toast-style message. The Home redirect alone must always remain the guaranteed behavior.
- The screen must never loop: launching our own activity is excluded by the self-exclusion rule.
- **Content depends on who owns the blocked app** (`ownersByPackage`), and **no variant has a quit option** (client brief Section 11; quitting starts only from the active session screen inside the app, PRD 9.5):
  - Held by a Deep Work session (alone, or together with a Quick Block — the session screen takes priority): "Your attention is protected. You chose to give this time to your work." + one button **Back to Deep Work**.
  - Held only by a Quick Block (even while a session is live): "Quick Block is on. You chose to block this app until HH:MM." (proposed copy, not final) + one button back to Home.
  - Which variant to show is chosen from `ownersByPackage` at the moment of the redirect.

**Service lifecycle**
- `onServiceConnected`: set `ServiceConnectionState.connected = true`; load the active protection from Room into the snapshot (this is how blocking resumes after reboot — Android restarts an enabled Accessibility service by itself; no app launch needed); emit a health transition.
- `onUnbind` / `onDestroy` / `onInterrupt`: set `connected = false`; emit `UNAVAILABLE(ACCESSIBILITY_NOT_CONNECTED)`.
- After the user re-enables the service in Settings, the UI shows **"Verifying…"** until the connected signal arrives (≥10 s on observed devices); timeout → show unavailable with a retry/repair action. Never trust the Settings toggle alone (PRD 13).
- Force-stop: no callbacks fire; the service stays dead until the user re-enables it (Android rule). On next launch, the app detects the gap and closes open health intervals at the last known-good timestamp (Section 11).

**Blocklist picker source (`InstalledAppsProvider`)**
- List launchable apps with a `<queries>` block for `MAIN`/`LAUNCHER` intents. **Do not** request `QUERY_ALL_PACKAGES` (Play-restricted, unnecessary).
- Exclude: our package, Settings, dialer/emergency, system UI, launchers, keyboards. Handle uninstalled packages found in a saved list gracefully (drop silently, log).

### 8.3 DND notification controller

- Mechanism: `NotificationManager` interruption filter, gated by notification-policy access (user grants via a Settings screen; request only when the user turns notification protection on — PRD 13).
- On enable: read and persist the **prior filter** (in the session/quick-block row, so a crash can't lose it), then set our filter.
- On restore: restore the prior filter **only if the current filter is still the one we set** — if the user changed DND themselves, respect it and log `DND_FILTER_CHANGED_BY_USER`.
- Filter level: `PRIORITY` (product decision confirmed 2026-10-15). This respects the user's existing Android DND exceptions for calls, messages, and conversations. Never use "total silence" (`NONE`), which also mutes alarms.
- Only Deep Work sessions use notification protection (Quick Block is app-blocking only, PRD 9.3/9.4) and at most one session is live, so no reference counting is needed.
- Recovery: any live/finalizable session with a stored `priorInterruptionFilter` restores on the recovery pass.

### 8.4 Foreground service & protection coordinator

- `ProtectionForegroundService` runs while any protection owner is live (session or Quick Block). Persistent, clearly labelled notification (Rule 3 spirit + Android requirement). Needs `POST_NOTIFICATIONS` on Android 13+ (request contextually before first protected start).
- Foreground-service **type** is required from Android 14. No standard type fits a focus timer cleanly; candidate is `specialUse` with a declared subtype, which needs a Play Console declaration. **Verification V-4:** choose and confirm the type against the target SDK rules at build time.
- Responsibilities: host `ProtectionCoordinator` (starts/stops controllers per owner, records health transitions), tick a ~30 s diagnostic heartbeat, post the "session complete → reflect" notification, run the expiry/finalize step.
- **Must not depend on a partial wake lock** to keep heartbeats during screen-off/Doze (spike finding). Heartbeat delays are expected and not a failure.
- Best-effort backup for completion: `AlarmManager.setAndAllowWhileIdle` (inexact, no special permission). Avoid exact-alarm permissions (Play-restricted). **Blocking correctness never depends on any timer** — it compares the clock at event time.

### 8.5 Boot and update recovery

- `BootReceiver` handles `BOOT_COMPLETED` (fires after the device is unlocked, when Room is readable) and `MY_PACKAGE_REPLACED`.
- Recovery pass (`SessionRecovery`): find live sessions/quick blocks → recompute remaining time (Section 6.4) → finalize overdue ones → restart the foreground service for the rest → restore stale DND → re-check permissions and write health transitions. Anything it cannot confirm becomes `INTERRUPTED`, never silently "fine" (PRD 15).
- The same pass also runs on every app launch and on `MainActivity.onResume`.

### 8.6 Permissions & consent

| Permission / capability | When requested | Notes |
|---|---|---|
| Accessibility service | First time blocking is needed, **after** the standalone disclosure + affirmative consent screen | Store `accessibility_consent_at` + `accessibility_disclosure_version`; re-show if the copy version changes |
| DND policy access | When user turns on notification protection | Opens system Settings; re-check on resume |
| `POST_NOTIFICATIONS` (33+) | Before first protected start | Needed for the foreground notification |
| `QUERY_ADVANCED_PROTECTION_MODE` (36+) | Manifest only | Lets the detector read and observe Android Advanced Protection Mode; approved exception to the normal permission list |
| Battery optimization | During OEM guidance, advisory | Open Deep Work's app-details settings so the user can find their OEM's background-activity controls. Never use the direct "request ignore" permission, which has Play restrictions. |
| `RECEIVE_BOOT_COMPLETED` | Manifest only | — |
| **Not requested** | — | `INTERNET`, `PACKAGE_USAGE_STATS`, `SYSTEM_ALERT_WINDOW`, `QUERY_ALL_PACKAGES`, exact-alarm permissions |

A `PermissionStateObserver` re-checks on `onResume` and while protection is live, feeding `HealthReason` transitions. Disclosure copy template: PRD 9.2. Consent-declined path: timers/goals/reflection still work, blocking shown as unavailable, disclosure re-openable from Settings (journey map Section 3).

### 8.7 Advanced Protection Mode (Android 16+, API 36)

- `AdvancedProtectionDetector` uses `AdvancedProtectionManager` behind an `SDK_INT >= 36` guard, declares `QUERY_ADVANCED_PROTECTION_MODE`, reads `isAdvancedProtectionEnabled` on initialization, and registers the runtime callback. **Verification V-6:** test this detector on a real Android 16/API 36+ device when one is available (fast follow — not a build blocker).
- Accessibility enabled/connected state remains the source of truth. If AAPM is on but the service remains enabled and connected, blocking can remain `ACTIVE`. If AAPM is on and the service is no longer enabled or connected, app-blocking health is `UNAVAILABLE(ADVANCED_PROTECTION_ENABLED)` with honest copy. No workaround is attempted.

### 8.8 OEM guidance

- `ManufacturerDetector` (`Build.MANUFACTURER`/brand, incl. sub-brands: realme/OPPO/OnePlus, POCO/Xiaomi, vivo, samsung) selects an `OemGuidanceProvider` with brand-specific *instructions and settings deep links* (best effort — links can break; always show text steps too).
- Guidance is **advisory**. OEM toggles (e.g. vivo "Allow background usage") generally can't be read programmatically, so we only store `oem_guidance_acknowledged` (user-attested). Never mark protection unavailable because a standard battery check is false when OEM guidance was followed (spike finding, vivo V2509).
- Log manufacturer, model, Android version and health state in diagnostics for support. POCO/Xiaomi guidance ships only after that testing is done (PRD 12 pending item); until then it falls back to generic guidance.

### 8.9 Diagnostics

- `DiagnosticLogger` writes rows immediately (Rule 7). Event types (from the spike, kept for continuity): `SERVICE_STARTED`, `HEARTBEAT`, `APP_DETECTED`, `BLOCK_ENFORCED`, `BLOCK_ENFORCEMENT_FAILED`, `BLOCK_SHOWN`, `PERMISSION_REVOKED`, `BOOT_RECEIVED`, `SERVICE_RECOVERED`, `CLOCK_CHANGED`, `ONBOARDING_COMPLETED`, plus health transitions.
- Every row is tagged with manufacturer, model, Android version via a common header when exported.
- Contains no window content, no notification content, no typed input (Rule 1). Package names of blocked apps are the most sensitive field — local only, exported only by explicit user action.

---

## 9. Feature Designs (by PRD section)

### 9.1 Deep Work Session (PRD 9.1, journey map Section 3)

**Start flow (Focus tab):** goal text → duration (presets + custom) → per-session app selection from the saved blocklist → notification-protection toggle (defaults from settings) → **Start**.

`StartSessionUseCase`:
1. Validate no other live session exists.
2. If blocking or notification protection is requested, run **preconditions**: consent recorded? Accessibility enabled and connected? DND access (if notifications on)? `POST_NOTIFICATIONS`? Missing pieces route to the onboarding/permission-repair screens; the user may decline and start **without** that protection (session then records `PROTECTION_UNAVAILABLE`; see Decision D-5).
3. Insert `SessionEntity(status = ACTIVE, …)` **first** (Rule 7), including the `blockedApps` snapshot and `priorInterruptionFilter` if applicable.
4. Call `BlockingController.startProtecting` / `NotificationController.enable`; start `ProtectionForegroundService`; write initial `health_event` rows.

**During the session:** UI is optional — the user is expected to leave the app (PRD 8). `ActiveSessionViewModel` derives remaining time from Section 6.4, never from a ticking counter.

**Completion:** planned end reached → status `COMPLETED`, stop controllers (restore DND if last owner), `IntegrityCalculator` finalizes `integrityState` + `protectedDurationMs`, post a completion notification, open Reflection. If the process was dead at the planned end, the recovery pass finalizes it on next opportunity.

### 9.2 Quit Friction — Deep Work only (PRD 9.5)

A standalone, isolated feature module so it can be user-tested before full build (PRD 9.5 "validate before full build").

```
Step 1: reason (required, non-blank)
Step 2: type exactly  I WANT TO QUIT THIS SESSION  → "Continue" enables (paste/clipboard menu disabled)
Step 3: 60 s countdown → "Quit Session" enables; "Go back to my session" available throughout
```

- `QuitFrictionState` lives in a ViewModel with `SavedStateHandle`; the countdown stores a deadline (`elapsedRealtime + 60 s`) so rotation doesn't reset it. Leaving the flow or process death **resets** progress (more friction, simpler, consistent with "deliberate").
- Copy is supportive, never shaming (PRD 3). It reads as "helping you keep a promise".
- On confirm → `QuitSessionUseCase`: status `QUIT`, `endedAt`, `actualDuration = now − start`, stop protection, finalize integrity, then Reflection. A quit session appears in History but is **not** counted as completed. "Early goal completion" (3 h planned, done at 2 h) uses this same path; Reflection may record `ACCOMPLISHED` (journey map Section 4).
- Quick Block does **not** use this module (Decision A-5).

### 9.3 Post-Session Reflection (PRD 9.6)

One screen, three tappable groups: goal outcome (3), distraction count bucket (4), optional distraction sources (multi-select). Target ≈ 10 s. Saves `goalOutcome`, `distractionBucket`, `distractionCategories` in a single write. Reachable from: completion notification, immediate navigation after completion/quit, or the pending-reflection prompt on next open.

### 9.4 Quick Block (PRD 9.3, client-resolved)

**UI (Block tab):** saved apps as toggle chips (all preselected) → duration control (30 min / 1 h / 2 h / custom) → **slide-to-block** control. Directly above the slider show a plain-language line: *"Blocked apps stay blocked until the time ends."* (mirrors the client's reference; honest before commitment).

`StartQuickBlockUseCase`: persist one `QuickBlockEntity` per slide first → `BlockingController` only (no notification protection) → foreground service → health rows. Starting a new Quick Block never replaces an existing one. No early-cancel affordance exists anywhere, and no reachable path looks like one. Expiry and finalization follow Section 6.2 independently for every block. Slide-to-confirm is a reusable `core/ui` component (deliberate gesture, must not trigger from accidental touches: require a full-width drag, spring back after a successful start or early release).

**Open:** maximum custom duration. The client's reference app allows up to 30 days; with no exit, an over-long accidental block is severe. See Decision D-8.

**Parallel Quick Blocks (D-11):** The setup remains available after a
block starts so the user can create another independent Quick Block.
Each Quick Block persists its own selected-app snapshot and expiry.
The Block tab lists live blocks as compact expiry rows; each opens a
read-only detail screen with its apps and remaining time. Expiry and
finalization are independent. No early-cancellation route exists for
any individual block.

### 9.5 History, Reports, Streak (PRD 9.7, 9.8)

Read-only feature over the queries in Section 7.2. MVP shows: filters (Today/Week/Month/custom), Focused Time, Protected Time, Sessions, Goal Completion, Distraction Attempts, Average Session Length, simple directional week/month comparison, current + longest streak (subtle). Each history row shows goal, duration, status, and integrity state (shown honestly, never hidden). Quick Blocks never appear here. Percentage comparisons and the trend chart are V1-full-scope (PRD 7.2, confirmed) and are added later without schema change.

### 9.6 Profile & Settings (PRD 9.9)

Name, theme, default duration/goal behavior, daily target (off by default), notification-protection default, Quick Block default duration, manage saved blocklist, permissions & protection status (with repair actions), OEM guidance, view/export data (diagnostics export), delete data, Privacy Policy, Terms, version. Protection status here is the same `HealthSnapshot` used everywhere — one source of truth.

---

## 10. Navigation & Screen Inventory

Single-activity app. Bottom bar: **Focus · Block · History · Profile** (PRD 17).

| Screen | Tab / entry | ViewModel | Refs |
|---|---|---|---|
| Focus home (start) | Focus | `FocusHomeViewModel` | PRD 8, 9.1 |
| Session setup | Focus → Start | `SessionSetupViewModel` | 9.1 |
| Active session | Focus (live) | `ActiveSessionViewModel` | 9.1 |
| Quit friction (3 steps) | Active session | `QuitFrictionViewModel` | 9.5 |
| Reflection | after end / notification | `ReflectionViewModel` | 9.6 |
| Blocklist manager | Block | `BlocklistViewModel` | 9.2 |
| Quick Block | Block | `QuickBlockViewModel` | 9.3 |
| Accessibility disclosure + consent | onboarding (contextual) | `ConsentViewModel` | 9.2, 13 |
| Permission repair / "Verifying…" | contextual | `PermissionRepairViewModel` | 13, 15 |
| OEM guidance | contextual / Profile | `OemGuidanceViewModel` | 12 |
| Interruption screen | launched by service | (stateless) | 9.2 |
| History list + filters | History | `HistoryViewModel` | 9.7 |
| Reports / streak | History | `ReportsViewModel` | 9.7, 9.8 |
| Settings, data delete, export | Profile | `SettingsViewModel` | 9.9 |

Contextual permission screens (never at first launch — PRD 13) are entered from Start/Quick Block preconditions and from Profile → Protection status.

---

## 11. Health Timeline → Integrity & Protected Time

This is the concrete, buildable definition of PRD Section 10's `protectedDuration` and PRD 15's honesty rule.

**Recording:** whenever a mechanism's health changes, insert a `health_event` (owner, mechanism, health, reason, timestamps). The timeline is *event-sourced*: state persists until the next event. Heartbeats are **not** timeline events.

**Computing (at session end / finalize) — `IntegrityCalculator`, pure Kotlin:**

```
required = { APP_BLOCKING if blockedApps not empty } ∪ { NOTIFICATION if enabled }
for each m in required:
    activeIntervals[m] = intervals in [start, end] where latest event for m has health == ACTIVE
        // before the first event: treated as UNAVAILABLE (never assume protection)
protected = intersection of activeIntervals[m] over all m in required
protectedDuration = total length of `protected`

integrityState =
    PROTECTION_UNAVAILABLE   if required is empty (see D-5) or protectedDuration == 0
    PROTECTED                if protectedDuration >= actualDuration - tolerance
    PARTIALLY_PROTECTED      otherwise
```

Rules:
- `tolerance` is a small constant (order of a couple of seconds) to absorb start/stop skew; tune in build, never large.
- **Unobserved gaps count as not protected.** If the process was killed or Accessibility was force-stopped and the next check finds protection down, the last `ACTIVE` interval is closed at the last known-good timestamp (latest of last health event, last heartbeat, last block attempt) — not at "now". Doze-delayed heartbeats can only make this *undercount*, which is the honest direction.
- `DEGRADED` counts as not protected (conservative). Refine trigger definitions with real device data.
- `protectedDuration` for Quick Block is not computed or stored (Quick Block has no session record); its health rows exist for diagnostics only.
- Interval math within one boot uses `elapsedRealtime`; across a reboot it uses wall-clock timestamps (Section 6.4).
- This function is the one place where honesty is enforced in code. It gets the heaviest unit-test coverage (Section 14).

---

## 12. Edge Case → Mechanism Map (PRD 14, journey map Section 10)

| Edge case | Mechanism | Outcome |
|---|---|---|
| Screen locked | Accessibility service + foreground service keep running; time from `elapsedRealtime` | Passed on tested devices |
| Backgrounding 15 min | Same | Passed |
| Reboot | System restarts enabled Accessibility service → `onServiceConnected` loads persisted protection; `BootReceiver` restarts foreground service + recovery pass | Passed (blocking works before app is opened) |
| Force-stop | Cannot self-recover (Android rule). Health = `UNAVAILABLE`; user re-enables Accessibility; "Verifying…" waits for connected signal | Expected behavior, documented |
| Battery Saver / long idle (Doze) | Heartbeats may be delayed; state-based health unaffected | Passed |
| Permission revoked mid-session | `PermissionStateObserver` + service callbacks → `UNAVAILABLE`, session `INTERRUPTED`, repair prompt, timeline records the gap | Passed |
| Advanced Protection Mode (Android 16+, API 36) | Detector observes AAPM; if it coincides with a lost enabled/connected Accessibility service, report `UNAVAILABLE(ADVANCED_PROTECTION_ENABLED)` + honest copy | Designed; real-device check pending (V-6) |
| Process killed | Room state + `SessionRecovery` on next launch/boot | Designed |
| System time change | Same-boot math uses `elapsedRealtime`; anomaly flagged | Designed |
| Time zone change | Stored `zoneId` used for day-bucketing | Designed |
| Uninstall/reinstall | Local data is gone (backup disabled — D-6); no session survives | Decision pending D-6 |
| Blocking service stops | `onUnbind`/`onDestroy` → `UNAVAILABLE`; repair action | Designed |
| Background restrictions / OEM killers | Advisory OEM onboarding; state-based health; honest integrity | Partly validated; Xiaomi/POCO + drift pending |
| Alternate open paths (shade, recents, search, widgets, split-screen, PiP, deep links) | All produce window-state events for the target package; **not assumed** — verify each (Section 14.3) | Verification required |
| Deep Work session + Quick Block at once | Union of packages; each owner ends on its own terms; quitting a session never unblocks Quick Block apps | Decision D-10 (locked) |

---

## 13. Security & Privacy

- **Permissions in the manifest (complete list):** `BIND_ACCESSIBILITY_SERVICE` (on the service), `FOREGROUND_SERVICE` (+ type permission per V-4), `POST_NOTIFICATIONS`, `RECEIVE_BOOT_COMPLETED`, notification-policy access, `<queries>` for launcher apps. **Nothing else** without a documented decision.
- All data local (Room + DataStore). No `INTERNET`. Nothing leaves the device except a user-initiated diagnostics export.
- The Accessibility service reads package names only; no content, no logging of content (Rule 1). Disclosure copy states this limit explicitly (PRD 9.2).
- Auto-backup: recommend **disabled** for the MVP (`allowBackup="false"` or explicit exclusion rules) so goals/quit reasons aren't copied to cloud backup and "uninstall = data gone" matches the client's own mental model. Decision D-6.
- Release builds: R8 minification on; no debug logging of goals/reasons; no crash SDK (D-4).
- No database encryption in the MVP (adds complexity, low marginal value for local-only goal text) — revisit if the client's threat model requires it.
- Play submission artifacts (Accessibility declaration, Data Safety, review video) are product tasks tracked in PRD Section 12, not code.

---

## 14. Testing & QA

### 14.1 Automated
- **Domain (JVM):** `IntegrityCalculator` (all-active, mid-session loss, never-active, gap after force-stop, two mechanisms, tolerance edge), `SessionStateMachine` transitions, timekeeping with a `FakeClock` (same-boot vs post-reboot, clock change), streak/day-bucketing across zones, report aggregations.
- **Data:** Room in-memory DAO tests; migration tests once the schema changes.
- **UI:** Compose tests for Quit Friction (paste disabled, phrase gating, countdown), slide-to-confirm (accidental-touch resistance), reflection (≈10-second flow).

### 14.2 Real-device regression (no emulator available)
This machine cannot run the Android emulator (no hardware virtualization), and OEM behavior is the risk anyway, so **all instrumented/system testing is on physical devices.** Re-use the spike's 10-scenario matrix as the standing regression checklist on every tested device: basic block, screen lock, 15-min background, reboot, force-stop, Battery Saver, long idle (2 h+), manufacturer setting drift (24–48 h), DND protection, permission revoked. Add: Quick Block expiry, session completion with the app killed, Reflection after quit.

### 14.3 Alternate-surface verification (PRD 14)
For each surface, open a blocked app that way during a live protection and record PASS/FAIL per device:
notification-shade shortcut · recents · app-drawer search · home-screen widget · split-screen · picture-in-picture · deep link from another app. Record results in `feasibility_conclusion.md` (evidence lives there, per its update rules).

### 14.4 MVP validation instrumentation
The PRD's validation metrics (activation, permission-enable rate, integrity rate, sessions/week, completed-vs-quit, quit-reason mix, W1/W4 retention, willingness to pay) are **not** all derivable from local-only data on the developer's side — retention across users needs some signal leaving the device. See Decision D-4.

---

## 15. Open Decisions & Verification Items

Owner = who resolves. None blocks starting the build except where noted.

### Decisions (need Aditya / client)

| ID | Decision | Recommendation | Blocks build? |
|---|---|---|---|
| D-1 | `minSdk` (PRD Q1) | **Locked: 30.** Evidence-backed (oldest tested device: Android 11) | Resolved |
| D-2 | Final `applicationId` | Client to confirm; immutable after publish | Yes — at project creation |
| D-3 | Counting rules: which statuses count toward Focused Time; what qualifies for streak; treatment of `INTERRUPTED_RECOVERED` (PRD Q8/Q9) | Count only `COMPLETED` for streak; Focused Time = `actualDuration` of `COMPLETED` + `QUIT` + `INTERRUPTED_RECOVERED`, shown honestly with integrity; confirm with client | No (before History ships) |
| D-4 | How to measure MVP validation metrics under "local only" privacy | **Undecided — Aditya to decide before the pilot.** Option A: manual (tester interviews + exported diagnostics logs). Option B: opt-in minimal analytics (needs client sign-off + Data Safety/Privacy Policy updates). Nothing in the build depends on this until the pilot | No (before pilot) |
| D-5 | Session with nothing to protect (no apps, notifications off) | Allow; store `PROTECTION_UNAVAILABLE` with reason "not requested"; History label "No protection selected" (not a failure look) | No |
| D-6 | Cloud backup policy | Disable for MVP | No |
| D-7 | Can Reflection be skipped? | Allow skip; re-prompt once on next open; then leave pending | No |
| D-8 | Quick Block minimum/maximum duration (no exit exists) | **Locked: capped at 24 h** (PRD 9.3). His reference app allowed 30 days; ours is deliberately narrower given there's no exit | Resolved |
| D-9 | Quit reason format (PRD says "reason" only) | Preset chips + free-text "Other" so quit-reason distribution is measurable | No |
| D-10 | Overlapping Deep Work session + Quick Block | **Locked:** allowed. Each protection owns its own apps and ends independently (session: quit friction or planned end; Quick Block: expiry only). Quitting a session never unblocks an app a Quick Block also holds | No |
| D-11 | Parallel Quick Blocks | **Locked:** allowed. Each Quick Block stores its own selected-app snapshot and expiry. Packages are blocked by the union of active blocks; a package in more than one remains blocked until the final applicable block expires. There is no early-cancellation UI for any block. | Resolved |

### Verification items (do during build; each has a fallback)

| ID | Verify | Fallback |
|---|---|---|
| V-1 | Launching `InterruptionActivity` from the Accessibility callback after the Home redirect works on tested OEMs | Full-screen-intent notification → toast-style message; Home redirect stays guaranteed |
| V-2 | What the spike manifest actually declared; whether `TYPE_WINDOW_STATE_CHANGED` alone suffices (no window-content capability) | Add windows-changed only if a surface test fails without it |
| V-3 | DND filter level | `PRIORITY`, confirmed 2026-10-15; never `NONE` |
| V-4 | Foreground-service type for Android 14+ and its Play declaration | Choose per target SDK rules |
| V-5 | OEM guidance link without the restricted battery-exemption request | Open Deep Work's app-details settings screen |
| V-6 | `AdvancedProtectionManager` detection and callback on a real Android 16/API 36+ device | Treat any unexpected Accessibility loss as `UNAVAILABLE`; use the AAPM reason only when the detector is enabled |

### Evidence still pending (from `feasibility_conclusion.md`, fast follow)
POCO/Xiaomi-ecosystem testing · Manufacturer Setting Drift results (24–48 h) · real Android 16/API 36+ device check.

---

## 16. PRD Deltas Found While Designing (propose a PRD patch)

1. **Section 10 data model:** add `blockedAttemptCount` (PRD 9.5 already says to store it; Section 6 metric needs it); add live statuses `ACTIVE`/`INTERRUPTED` to `status`; `distractionCount` is a self-reported *bucket*, distinct from the attempt count.
2. **Section 6 vs Section 11:** validation metrics imply telemetry; the privacy section says local-only. Needs an explicit statement (D-4).
3. **Section 9.3:** Quick Block needs a stated min/max duration (D-8).
4. **Section 9.5:** specify quit-reason format (D-9).
5. **Section 9.9:** "delete data/account" — there are no accounts in the MVP; reword to "delete data".

---

## 17. Traceability

| PRD section | Implemented by |
|---|---|
| 6 Success metrics | `data/local/db` queries (7.2), `IntegrityCalculator` (11), `feature/history` |
| 7.1 #1 Deep Work Sessions | `domain/session`, `StartSessionUseCase`, `feature/focus`, `ProtectionForegroundService` |
| 7.1 #2 App Blocking | `platform/accessibility`, `EnforcementSnapshot`, `InstalledAppsProvider`, `feature/block` |
| 7.1 #3 Notification Blocking | `platform/notification/DndNotificationController` |
| 7.1 #4 Quick Block | `QuickBlockEntity`, `StartQuickBlockUseCase`, `core/ui/SlideToConfirm`, `feature/block` |
| 7.1 #5 Quit Friction | `feature/quitfriction`, `QuitSessionUseCase` |
| 7.1 #6 Reflection | `feature/reflection` |
| 7.1 #7 History | `feature/history`, Room queries |
| 7.1 #8 Streak | streak query + day-bucketing (7.2, 6.4) |
| 7.1 #9 Profile & Settings | `data/local/prefs`, `feature/profile` |
| 7.1 #10 Integrity reporting | `health_event` timeline + `IntegrityCalculator` |
| 9.2 disclosure / 13 consent | `feature/onboarding`, `ConsentStore` |
| 11 Reliability / offline / privacy | Rules 1–8, Sections 6, 8.4–8.5, 13 |
| 12 Feasibility conclusions | Decisions A-1…A-10, Section 8, Section 15 |
| 14 Edge cases | Section 12 + 14.3 |
| 15 Session integrity | Section 6.3 + 11 |
| 17 Navigation | Section 10 |
