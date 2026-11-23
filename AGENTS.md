# AGENTS.md — Deep Work Android App

Read this file before doing anything in this repo — it's short, and
the rules in it (Sections 2–6) apply to every task, every session.

**The four docs in `docs/` are not part of that.** They're long, and
re-reading all of them for a small fix wastes tokens for no benefit.
Section 1 below defines exactly when a full doc read is required —
follow that, don't default to re-reading everything every time.

## 1. Source-of-truth documents — when to read them

**Full read of all four, in this order, only when starting a new
module** (i.e. the first task of work on M0, M1, M2, etc.):

1. `docs/prd.md` — what to build (product scope, behavior, copy).
2. `docs/user_journey_map.md` — the user-facing flow and decision points.
3. `docs/architecture.md` — how to build it (stack, schema, platform integration, rules).
4. `docs/module_breakdown.md` — the build order and what "done" means for each module.

**For a tweak, fix, or follow-up inside a module already underway**
(the module you most recently worked on in this repo), do not re-read
all four from scratch. Use what you already know from starting that
module, and only re-open the specific section of a specific doc that
the tweak actually touches — e.g. fixing a copy string only needs the
relevant PRD line, not the whole file.

**If unsure whether a task is "starting a new module" or "a tweak within
the current one," ask rather than guessing — that ambiguity is worth a
quick check, re-reading everything by default is not.**

**If any of the docs conflict with each other, stop and ask before
implementing anything.** Do not silently pick one and proceed — flag
the conflict and wait for confirmation.

## 2. Build discipline

Build **one module at a time**, in the order given in
`module_breakdown.md`. Do not start the next module until the current
module's "Done when" criteria are met. Do not build ahead, and do not
build features outside the current module's stated scope even if they
seem related.

## 3. Non-Negotiable Engineering Rules

These apply to every module, restated here (source: `docs/architecture.md`
Section 2) so they stay in view for the whole session, not just at the
start:

1. **Never read window content.** The Accessibility service consumes package/window-change events only — no `getRootInActiveWindow()`, no node traversal, no logging of text, notification content, or typed input.
2. **No network.** No `INTERNET` permission, no HTTP client, no analytics/crash SDK unless an explicit decision says otherwise.
3. **Never claim protection that isn't confirmed.** Protection state comes only from real signals. Never default to "protected."
4. **Never overcount protected time.** When unsure, count less.
5. **Platform code lives behind interfaces** (`BlockingController`, `NotificationController`, `PermissionChecker`, `Clock`). Domain and UI never import `android.accessibilityservice.*` or `NotificationManager` directly.
6. **The enforcement hot path never touches disk.** The Accessibility callback reads an in-memory snapshot only.
7. **Persist before acting.** Write intended state to Room *before* starting protection; write every state transition immediately, never batched.
8. **Time uses `elapsedRealtime` within a boot; wall-clock only for display/day-bucketing/cross-reboot fallback.**
9. **Never block the app itself, Android Settings, the dialer/emergency apps, or system UI.**
10. **Copy never promises unbreakable blocking.** "Focus support," never "impossible to bypass."
11. **No feature outside the current MVP module scope** without a PRD/breakdown change.

## 4. Folder structure

Follow the package layout in `docs/architecture.md` Section 5 exactly — do
not invent a different structure. Summary:

```
core/        — theme, shared UI components, Clock, common utils
domain/      — pure Kotlin: models, repository interfaces, state machines, use cases. No android.* imports.
data/        — Room, DataStore, repository implementations
platform/    — everything touching Android system APIs (accessibility, notification, service, boot, permission, oem, apps, diagnostics)
feature/     — one package per feature (focus, quitfriction, reflection, block, history, profile, onboarding)
```

Layer rule: `feature/*` → may use `domain/*`, `core/*` only, never
`platform/*` or `data/*` directly. `domain/*` stays pure Kotlin and
unit-testable on the JVM.

## 5. Coding style

- Kotlin official style guide as the baseline.
- One class/composable per file, placed in the package Section 4 specifies — don't dump multiple classes in one file.
- Consistent naming by role, matching `docs/architecture.md`: `XyzUseCase`, `XyzRepository`, `XyzViewModel`, `XyzEntity`, `XyzController`.
- Prefer clarity over cleverness; no premature optimization.
- Set up `ktlint` (or equivalent) in M0 so formatting is enforced automatically rather than relying on memory across sessions.

## 6. Product and UX continuity

Treat approved product decisions as system-wide patterns, not isolated
screen-level choices. Before implementing or changing UI, check the
relevant established flow and shared components, then preserve it unless
the user explicitly changes the decision.

- Keep visual structures consistent: related settings use the same
  category headings, in-category row spacing, and full-width section gaps
  already approved for Profile.
- Reuse approved interaction patterns. In particular, a sensitive Android
  permission must show its purpose and consent screen before opening Android
  Settings; never bypass that disclosure from a new entry point.
- Be proactive: flag inconsistent copy, duplicated destinations, surprising
  navigation, missing confirmation after destructive actions, or permission
  flows that could surprise a user before implementing them.
- When a request affects a shared behavior, audit the other entry points for
  the same behavior so the product does not drift between features.
- Preserve the calm dark, monochrome, low-distraction direction. Use icons
  where they improve recognition, but do not add decorative noise.

## 7. Build & test commands

Standard Gradle Android commands — confirm these match once M0 creates
the actual project, and update this section if anything differs:

```
./gradlew build                      # full build
./gradlew testDebugUnitTest          # JVM unit tests (domain layer — Section 14.1)
./gradlew connectedDebugAndroidTest  # instrumented tests, needs a connected device
./gradlew installDebug               # install on a connected device
./gradlew ktlintCheck                # style check, once set up
```

Real-device testing is required for anything in `platform/*` — no
working emulator is available for this project (see
`docs/architecture.md` Section 14.2). Do not report a platform module as
"done" based on emulator or unit-test results alone.
