# Deep Work Android App — Module-wise Breakdown

**Version:** V1.0
**Source-of-truth chain:** `prd.md` (V2.3) → `user_journey_map.md` → `architecture.md` (V2.0) → this document.
**Purpose:** slice the confirmed product + architecture into buildable,
agent-sized chunks, in an order that respects real dependencies and
gets the riskiest, device-dependent work done early — not last.

---

## 1. How To Use This Document

- Each module below is sized to hand to a coding agent as one task/PR.
  It lists what to build, which files/packages it touches (paths match
  `architecture.md` Section 5), what "done" looks like, and what is
  explicitly out of scope for that module.
- **Every module inherits the Non-Negotiable Engineering Rules**
  (`architecture.md` Section 2) — not repeated per module, but they
  apply to all of them. Rule 1 (no window content) and Rule 3 (never
  claim unconfirmed protection) matter most for M3–M7.
- Modules are numbered in **recommended build order**, not necessarily
  the order they'll be delivered — Section 3 explains where two modules
  can run in parallel.
- "Depends on" lists the modules that must be functionally complete
  first (not just started).
- Decisions/verifications from `architecture.md` Section 15 are placed
  in the module they belong to, not left as a separate late step.

---

## 2. Build Order & Why

```
M0  Project scaffolding
M1  Core domain & data layer               ─┐
M2  Platform interfaces, fakes, use cases   ├─ can build in parallel with M0 finishing
                                            ─┘
M3  Accessibility blocking (real, on-device)
M4  DND notification controller (real, on-device)
M5  Foreground service, protection coordinator, boot recovery
M6  Permissions, consent, OEM guidance
M7  Interruption screen (both variants)
M8  Deep Work session feature (Focus tab)
M9  Quit Friction (standalone — validate with users before M8 fully ships)
M10 Reflection
M11 Block tab: blocklist manager + Quick Block
M12 History, Reports, Streak
M13 Profile & Settings
M14 Cross-cutting QA: edge cases, real-device regression, Play submission prep
```

**Why this order, specifically:**
- **M1–M2 before any feature UI.** The schema and interfaces are the
  contract everything else is written against; changing them after
  features exist is expensive. M2's fakes mean M8–M13 can be built and
  demoed on an emulator/any device *before* M3–M7 are finished — this
  is what makes the "no working emulator, real devices needed" limit
  (`architecture.md` 14.2) not a bottleneck for everything.
- **M3–M7 come before the feature modules that depend on them**,
  because they're the highest-risk, device-dependent work
  (`feasibility_conclusion.md` is the evidence; V-1 through V-6 are the
  remaining unknowns). Confirming these early means M8/M11 aren't built
  against assumptions that later change.
- **M9 (Quit Friction) is called out separately** even though it slots
  naturally into M8, because PRD Section 9.5 explicitly wants it
  validated in isolation with 8–12 users *before* full implementation.
  Build it as its own launchable module so that testing can happen
  without the rest of the app being finished.
- **M14 is last** but its checklist items (alternate-surface
  verification, OEM regression, Play submission artifacts) should be
  *tracked* from day one — it's where PRD Section 12's still-pending
  evidence (Xiaomi/POCO, Manufacturer Setting Drift, AAPM) gets closed
  out, not introduced.

---

## M0 — Project Scaffolding

**Depends on:** nothing.

**Build:**
- New Android Studio project, single `:app` module, package `com.deepwork.app` (placeholder — swap once D-2/`applicationId` is confirmed, `architecture.md` Section 4).
- Gradle Kotlin DSL + version catalog (`libs.versions.toml`); `compileSdk`/`targetSdk` latest stable, `minSdk` 30 (locked, D-1).
- Add Hilt, Compose, Navigation Compose, Room, DataStore, Coroutines/Flow to the catalog — no feature code yet.
- `DeepWorkApplication` (Hilt entry) + `MainActivity` (empty Compose host) + `navigation/` with 4 placeholder tab destinations (Focus, Block, History, Profile — empty screens, just prove navigation works).
- `core/ui/theme/` — dark/monochrome color tokens, typography scale, spacing (PRD Section 16 direction), no component library yet.
- `core/time/Clock` interface + `SystemClock` implementation (Section 6.4) — needed everywhere, build it first.
- CI-equivalent sanity: project builds, installs, launches to the empty tab shell on a real device.

**Explicitly not in this module:** any real feature, any Room entity, any platform code.

**Done when:** app installs on a real device, shows 4 empty tabs, dark theme applied, no crashes.

---

## M1 — Core Domain & Data Layer

**Depends on:** M0.

**Build:**
- `domain/model/` — `Session`, `QuickBlock`, `SavedBlockApp`, `HealthEvent`, `BlockAttempt`, `ProtectionHealth`, `HealthReason`, `IntegrityState`, `SessionStatus`, `GoalOutcome`, `DistractionBucket`, `ProtectionOwner`, `OwnerType`, `Mechanism` (`architecture.md` Sections 6, 7.1).
- `data/local/db/` — Room `AppDatabase`, all entities from tech doc Section 7.1 (`SessionEntity`, `QuickBlockEntity`, `SavedBlockAppEntity`, `HealthEventEntity`, `BlockAttemptEntity`, `DiagnosticEventEntity`), DAOs, `TypeConverters`, exported schema JSON committed to the repo.
- `data/local/prefs/SettingsDataStore` — all keys from tech doc Section 7.3, with the defaults listed there (daily target off, notification protection default false, etc.).
- `domain/repository/` interfaces + `data/repository/` Room/DataStore-backed implementations, bound via Hilt.
- History/Reports queries (tech doc Section 7.2): sessions-in-range, sum aggregates, streak query with per-row `zoneId` day-bucketing. Queries only — no UI consumes them yet.
- Retention: `diagnostic_event` ring-buffer cap implemented now (tech doc Section 7.4), even though nothing writes to it yet.

**Explicitly not in this module:** any platform/Android-system code, any feature UI, any use case that starts real protection.

**Done when:** Room DAO tests pass in-memory for every entity; a settings screen isn't needed yet, but reading/writing each DataStore key is unit-tested.

---

## M2 — Platform Interfaces, Fakes, Core Use Cases

**Depends on:** M1.

**Build:**
- `domain/repository` (protection-facing) interfaces: `BlockingController`, `NotificationController`, `PermissionChecker` (tech doc Section 8.1) — pure contracts, no Android imports.
- `Fake*` implementations of each (in test source or a debug-only build variant) so everything downstream is testable without a device.
- `domain/session/SessionStateMachine` + `SessionRecovery` (state transitions from tech doc Section 6.1) as pure Kotlin.
- `domain/protection/IntegrityCalculator` — the honest-measurement function (tech doc Section 11). **This gets the heaviest test coverage in the whole project**: all-active, mid-session loss, never-active, gap-after-force-stop, two-mechanism, tolerance-edge cases, same-boot vs. post-reboot timekeeping (tech doc Section 6.4, use the `FakeClock`).
- `domain/usecase/`: `StartSessionUseCase`, `QuitSessionUseCase`, `StartQuickBlockUseCase`, `ReflectOnSessionUseCase` — wired against the fakes for now.
- Unit tests for the whole use-case layer, running against fakes.

**Explicitly not in this module:** real `AccessibilityBlockingController`, real `DndNotificationController`, any Android service, any UI screen.

**Done when:** the entire domain layer (state machine, integrity calculator, use cases) has passing JVM unit tests and zero dependency on real platform code. This module is the proof that Rule 5 (platform behind interfaces) actually holds.

---

## M3 — Accessibility Blocking (real, on-device)

**Depends on:** M2. **Needs a real Android device to verify** — this is the riskiest module in the project.

**Build:**
- `platform/accessibility/DeepWorkAccessibilityService` + `accessibility_service_config.xml` (tech doc Section 8.2): `android:isAccessibilityTool` absent/false, event types per **V-2** (start with `typeWindowStateChanged` only; add `typeWindowsChanged` only if a surface test in M14 requires it), `canRetrieveWindowContent="false"`.
- `EnforcementSnapshot` in-memory holder (Rule 6: hot path never touches disk), updated by a coroutine collecting the live-owner Room flows from M1/M2.
- Event handling algorithm exactly as tech doc Section 8.2 steps 1–6: package check → self-exclusion list (own app, system UI, launchers, IME, Settings, dialer/emergency — Rule 9) → active-owner check with `elapsedRealtime` → debounce → `GLOBAL_ACTION_HOME` → log `APP_DETECTED`/`BLOCK_ENFORCED`/`BLOCK_ENFORCEMENT_FAILED` → record `BlockAttempt`.
- Service lifecycle: `onServiceConnected` loads persisted protection into the snapshot and emits a health transition; `onUnbind`/`onDestroy`/`onInterrupt` emit `UNAVAILABLE(ACCESSIBILITY_NOT_CONNECTED)`.
- `platform/apps/InstalledAppsProvider` — launchable-app list via `<queries>` (never `QUERY_ALL_PACKAGES`), same exclusion list as above.
- `AccessibilityBlockingController` implementing the M2 interface, replacing the fake in the real (non-test) Hilt module.

**On-device checks before calling this done:**
- Basic detection + redirect works (re-run the spike's own scenario: open a monitored app, confirm `GLOBAL_ACTION_HOME` fires).
- **V-2:** confirm `typeWindowStateChanged` alone is sufficient — don't add `typeWindowsChanged` speculatively.
- Self-exclusion list actually prevents blocking Settings/dialer/our own app (Rule 9) — test deliberately, this is a "brick the phone" risk if wrong.

**Explicitly not in this module:** the interruption screen UI (M7), notification protection (M4), consent/disclosure screen (M6) — wire this against a temporary "already consented" test flag if needed to test in isolation.

**Done when:** on at least one real device, opening a configured package reliably redirects Home, self-excluded apps are never blocked, and `BlockAttempt`/health rows are written correctly.

---

## M4 — DND Notification Controller (real, on-device)

**Depends on:** M2. Can be built in parallel with M3 (different subsystem).

**Build:**
- `platform/notification/DndNotificationController` implementing the M2 interface (tech doc Section 8.3).
- Read + persist prior interruption filter into the owning `SessionEntity.priorInterruptionFilter` before setting ours (**V-3: `PRIORITY` is confirmed — never `NONE`**).
- Restore-only-if-still-ours logic; log `DND_FILTER_CHANGED_BY_USER` when the user changed it independently.
- Notification-policy-access permission request flow (contextual, only when the user turns the setting on).
- Recall: **Deep Work sessions only** — Quick Block does not use this controller at all (client-confirmed, tech doc Section 8.3/8.2).

**Done when:** enabling/disabling notification protection during a real session suppresses/restores notifications correctly on-device, and the prior-filter restore logic is verified with a manual DND-change-mid-session test.

---

## M5 — Foreground Service, Protection Coordinator, Boot Recovery

**Depends on:** M3, M4 (coordinates both controllers).

**Build:**
- `platform/service/ProtectionForegroundService` (tech doc Section 8.4): persistent labelled notification, hosts `ProtectionCoordinator` (starts/stops controllers per live owner, records health transitions), ~30s diagnostic heartbeat, session-complete notification, expiry/finalize tick for Quick Block.
- **V-4:** determine and declare the correct foreground-service type for the target SDK (Android 14+ requirement) — confirm in Play Console docs at build time, likely `specialUse` with a declared subtype.
- `platform/boot/BootReceiver` for `BOOT_COMPLETED` + `MY_PACKAGE_REPLACED` → runs `SessionRecovery` (tech doc Section 8.5): recompute remaining time, finalize overdue sessions/blocks, restart the service for the rest, restore stale DND, re-check permissions.
- Same recovery pass wired into app launch / `MainActivity.onResume`.
- `POST_NOTIFICATIONS` permission request (Android 13+), requested contextually before first protected start.

**On-device checks:** screen lock survival, 15-min backgrounding, reboot recovery, force-stop behavior (protection halts, no silent self-restart) — re-run the spike's own scenarios against the real implementation, not just the prototype.

**Done when:** a live session/Quick Block survives lock/background/reboot per the test matrix, and force-stop behaves exactly as documented (no workaround attempted).

---

## M6 — Permissions, Consent, OEM Guidance

**Depends on:** M3, M4, M5 (needs real controllers + service to check against).

**Build:**
- `platform/permission/PermissionChecker` real implementation (all six checks from tech doc Section 8.1), `ConsentStore` (persists `accessibility_consent_at` + `accessibility_disclosure_version`).
- `feature/onboarding/` — standalone Accessibility disclosure screen (PRD 9.2 data-minimization copy, exact wording), affirmative-consent gate before opening Android Settings, then a **"Verifying…"** state that waits for the real connected signal (≥10s observed, tech doc Section 8.2/8.6) before showing protection as available — never trust the Settings toggle alone.
- Consent-declined path: user can still use timers/goals/Reflection; blocking shown unavailable; disclosure reopenable later (journey map Section 3).
- `platform/permission/AdvancedProtectionDetector` — on API 36+ declare `QUERY_ADVANCED_PROTECTION_MODE`, read `isAdvancedProtectionEnabled` at initialization, and observe its callback. Accessibility enabled/connected state remains the source of truth: only report `UNAVAILABLE(ADVANCED_PROTECTION_ENABLED)` when AAPM is on and the service is not enabled or connected. Real Android 16/API 36+ device verification remains fast-follow (V-6), not a blocker here.
- `platform/oem/ManufacturerDetector` + `OemGuidanceProvider` — brand-specific instructions for vivo, Samsung, OPPO/realme, and OnePlus with a best-effort link to Deep Work's app settings, plus text fallback. Xiaomi/POCO uses generic advisory guidance until its device testing is complete; keep the provider structured for a later entry. **V-5**: never use the Play-restricted direct-request permission.
- `PermissionStateObserver` re-checking on resume + during live protection, feeding health transitions.

**Done when:** the full consent flow works end-to-end on-device (grant path and decline path), OEM guidance shows correct brand-specific text on at least the tested brands, and a revoked permission mid-session correctly degrades health without user action.

---

## M7 — Interruption Screen (both variants)

**Depends on:** M3, M6 (needs `ownersByPackage` and the confirmed consent/health state).

**Build:**
- `InterruptionActivity`, content chosen from `EnforcementSnapshot.ownersByPackage` at redirect time (tech doc Section 8.2):
  - Held by a Deep Work session (alone or with a Quick Block — session takes priority, client decision): **"Your attention is protected. You chose to give this time to your work."** + single button **Back to Deep Work**. No quit option (PRD 9.2/client brief Section 11 — quitting only starts from inside the active session, M9).
  - Held only by a Quick Block: proposed copy **"Quick Block is on. You chose to block this app until HH:MM."** (not final — confirm exact wording with client) + single button back to Home. No exit option.
- **V-1, do this first:** confirm launching an activity from the Accessibility callback after the Home redirect actually works on the tested OEMs. Android restricts background activity starts. If it fails, fall back in this order: full-screen-intent notification from the foreground service → in-service toast-style message. **The Home redirect itself must always remain guaranteed regardless of which fallback is used.**
- Screen must never loop (self-exclusion list from M3 already covers this).

**Done when:** on-device, opening a blocked app shows the correct variant based on which feature blocked it, with no quit affordance anywhere on either variant, and V-1's chosen approach is confirmed working (or its fallback is).

---

## M8 — Deep Work Session Feature (Focus tab)

**Depends on:** M2 (use cases), M6 (consent preconditions), M7 (interruption screen exists so the loop is demoable end-to-end).

**Build:**
- `feature/focus/` — session setup (goal text, duration presets + custom, per-session app selection from the saved blocklist, notification-protection toggle defaulted from settings), Start button wired to `StartSessionUseCase` including the M6 preconditions check (missing consent/permission routes to repair screens; user may proceed without that protection — D-5, recorded as `PROTECTION_UNAVAILABLE`).
- Active-session screen: remaining time derived per tech doc Section 6.4 (never a naive ticking counter), no interaction required to keep running (PRD 8).
- Completion handling: planned end reached → `COMPLETED`, controllers stopped, `IntegrityCalculator` finalizes the session, completion notification posted, hands off to Reflection (M10).

**Explicitly not in this module:** Quit Friction UI itself (M9) — just the entry point/button that launches it.

**Done when:** a full Deep Work session can be started, survives being left alone per PRD 8, completes naturally, and correctly shows `PROTECTED`/`PARTIALLY_PROTECTED`/`PROTECTION_UNAVAILABLE` depending on what actually happened during the on-device test.

---

## M9 — Quit Friction (standalone)

**Depends on:** M2 (`QuitSessionUseCase`). Deliberately buildable and testable **before** M8 is fully finished, per PRD 9.5.

**Build:**
- `feature/quitfriction/` as an isolated, directly-launchable module (tech doc Section 9.2): reason (required) → typed phrase `I WANT TO QUIT THIS SESSION` (paste/clipboard disabled) → 60s countdown (deadline stored as `elapsedRealtime + 60s` so rotation doesn't reset it; leaving/process-death resets the whole flow).
- Copy reviewed against PRD Section 3 (supportive, never shaming).
- Wired to `QuitSessionUseCase` on confirm: status `QUIT`, `actualDuration`, stop protection, finalize integrity, hand off to Reflection. Also used for the "early goal completion" path (journey map Section 4/Scenario 3).
- **This module only — Quick Block never calls it** (client-confirmed, no shared exit flow).

**Validation step (do this before wiring Quit Friction into the shipped M8 flow, per PRD 9.5):** build it launchable on its own (e.g. a debug entry point) and test it with 8–12 target users to check it reads as supportive, not controlling.

**Done when:** the 3-step flow works standalone, the user-validation round has run, and it's wired into M8's active-session screen as the only quit path in the app.

---

## M10 — Reflection

**Depends on:** M2 (`ReflectOnSessionUseCase`), M8 or M9 as the trigger (whichever finishes first — Reflection itself doesn't care which ended the session).

**Build:**
- `feature/reflection/` — one screen, goal outcome (3 options), distraction-count bucket (4), optional distraction sources (multi-select), single write on submit. Target ≈10 seconds (PRD 9.6).
- Reachable from: completion notification tap, immediate navigation after completion/quit, and a pending-reflection re-prompt on next app open (D-7: skippable, re-prompts once, then stays pending — don't nag further).

**Done when:** reflection completes in the intended handful of screens/taps, writes exactly one row update, and the skip/re-prompt behavior matches D-7.

---

## M11 — Block Tab: Blocklist Manager + Quick Block

**Depends on:** M2, M3 (blocking must work), M7 (interruption screen), M1 (`SavedBlockAppEntity`).

**Build:**
- Blocklist manager: add/remove from `InstalledAppsProvider` (M3) into `SavedBlockAppEntity` (PRD 7.1 #2 — single saved list, no categories/schedules).
- `feature/block/QuickBlockViewModel` + screen: saved apps as preselected toggle chips, duration control (30 min / 1 hour / 2 hours / custom, **capped at 24h — PRD 9.3, D-8 locked**), plain-language line above the control (mirroring the client's reference: *"Blocked apps stay blocked until the time ends."*), and a **slide-to-block** `core/ui` component (full-width drag gesture, springs back if released early — deliberately hard to trigger by accident).
- `StartQuickBlockUseCase` wiring: persist `QuickBlockEntity` first (Rule 7) → `BlockingController` only, no notification controller (client-confirmed, tech doc 8.2/8.3) → foreground service → health rows.
- **No early-cancellation UI anywhere, and no reachable path that looks like one** (client decision, PRD 9.3). Force-stop caveat is documented, not designed around.
- Multiple Quick Blocks may be live at once. Every Quick Block keeps its own app snapshot and expiry; the slide control springs back after every completed start so another independent block can be created. A Deep Work session may still overlap with any Quick Block.
- D-10 (locked): a Deep Work session and a Quick Block can run at once; each ends on its own terms independently.
- D-11 (locked): multiple Quick Blocks may run in parallel. Each owns its own selected-app snapshot and natural expiry; enforcement uses their union and a package remains blocked until the last applicable owner expires.

**Done when:** starting multiple Quick Blocks via slide-to-block reliably blocks the union of their chosen apps until each natural expiry, no exit UI exists in any screen state, and running them alongside an active Deep Work session behaves per D-10 (each ends independently; Deep Work's interruption screen takes priority for apps held by both).

---

## M12 — History, Reports, Streak

**Depends on:** M1 (queries already exist), M8/M9/M10 (need real session data to display).

**Build:**
- `feature/history/` — session list (goal, duration, status, integrity state shown honestly — PRD 15), filters (Today/Week/Month/custom range).
- `feature/history/ReportsViewModel` — Focused Time, Protected Time, Sessions, Goal Completion, Distraction Attempts, Average Session Length, simple directional week/month comparison ("up from last week" — no percentages yet, PRD 7.1/9.7 MVP scope). Quick Blocks never appear here (no session record exists for them).
- Streak: current + longest, subtle display only (PRD 9.8), using the day-bucketing rule from tech doc Section 6.4/7.2.
- **D-3 is still pending client confirmation** (which statuses count toward Focused Time/streak) — build against the tech doc's stated default (streak: `COMPLETED` only; Focused Time: `COMPLETED` + `QUIT` + `INTERRUPTED_RECOVERED`, each shown with its integrity state) and flag this module for a quick revisit once the client confirms.

**Explicitly not in this module:** percentage comparisons, trend chart (V1-full-scope, PRD 7.2 — confirmed feature, just not MVP-sequenced; the queries already support it without a schema change, so this becomes an additive follow-up, not a rebuild).

**Done when:** History correctly reflects real on-device test sessions (including a deliberately-interrupted one, to confirm integrity states display honestly), and streak/report numbers match manual counting of the test data.

---

## M13 — Profile & Settings

**Depends on:** M1 (DataStore keys already exist), M6 (protection status to display), M3/M4 (repair actions need real controllers).

**Build:**
- `feature/profile/` — name, theme, default duration/goal behavior, daily target (off by default), notification-protection default, Quick Block default duration, manage saved blocklist (links to M11), protection status + repair actions (same `HealthSnapshot` used everywhere — one source of truth, not a duplicate check), OEM guidance link, Privacy Policy/Terms/version.
- Diagnostics export: user-initiated text file via `FileProvider` + share sheet (tech doc Section 7.4/8.9) — never automatic, never networked.
- Delete data: real deletion across every Room table + DataStore + cancels any active protection (PRD 9.9 — reworded from "delete data/account" since there are no accounts in the MVP, per tech doc Section 16 delta #5).

**Done when:** every setting persists and is respected elsewhere in the app (e.g. changing the default duration actually changes M8's preset), delete-data leaves the app in a genuinely fresh state, and diagnostics export produces a readable, shareable log with no window/notification content in it (Rule 1 spot-check).

---

## M14 — Cross-Cutting QA & Submission Prep

**Depends on:** everything above being functionally complete.

**Build/verify (not new features — closing out what's already flagged):**
- **Alternate-surface verification (PRD 14, tech doc 14.3):** for each of notification shade, recents, app-drawer search, home-screen widget, split-screen, PiP, deep link — open a blocked app that way during live protection, record PASS/FAIL per tested device, log results into `feasibility_conclusion.md` (its own update rules apply, not this document).
- **Full regression matrix** (tech doc 14.2) re-run on real devices for the finished app, not just the throwaway prototype: basic block, screen lock, 15-min background, reboot, force-stop, Battery Saver, long idle (2h+), manufacturer setting drift (24–48h), DND protection, permission revoked, plus Quick Block expiry, session completion with app killed, Reflection after quit.
- **Still-pending evidence from the spike** (PRD 12): POCO/Xiaomi-ecosystem testing, Manufacturer Setting Drift results on all originally-tested devices, real Android 16/API 36+ device check for **V-6**.
- **Google Play submission checklist** (PRD 12): Accessibility API declaration, in-app disclosure/consent demonstrable independently of the Privacy Policy, Data Safety form + Privacy Policy + listing copy specific to the narrow use case, the review video (disclosure → consent → grant → refusal path → core blocking feature), confirm the app is not mis-declared as an accessibility tool.
- **D-4 decision point reached:** by this stage Aditya needs to have decided how MVP validation metrics get measured (manual pilot interviews + diagnostics export, vs. opt-in analytics) — this module doesn't build that, it's the checkpoint where it can no longer be deferred.

**Done when:** the regression matrix and alternate-surface matrix are both fully PASS (or have documented, accepted limitations), the Play submission checklist is complete, and `feasibility_conclusion.md` is updated with final evidence rather than "pending".
