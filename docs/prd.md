# Deep Work Android App --- Product Requirements Document (PRD)

**Version:** V2.3 (MVP-first) --- minSdk 30 and Quick Block's 24h cap
locked in Section 20/9.3; V2.2: interruption-screen behavior clarified
(no quit option; Quick Block variant; Deep Work takes priority);
V2.1 changes: feasibility spike complete: App
Blocking confirmed as AccessibilityService + Home-redirect, Notification
Protection confirmed as DND policy access, Quick Block early-cancellation
resolved with client (no exit, slide-to-block gesture), AAPM edge case
documented, Section 12 gate resolved with residual monitoring items;
data-minimization scope boundary and full Play submission checklist
added (flagged by Codex as missing)\
**Status:** Draft\
**Product Type:** Android application\
**Primary Product Promise:** Protect your attention. Do meaningful work.

------------------------------------------------------------------------

## 1. Product Overview

Deep Work is a minimalist Android application designed to help users
protect their attention during periods of meaningful, focused work.

The product is not intended to become a general productivity suite, task
manager, calendar, habit tracker, journaling application, or social
product. Its purpose is narrow: help a user deliberately choose what
deserves their attention, commit a period of time to it, protect that
commitment from selected distractions, complete the session, and briefly
reflect on the outcome.

The core product loop is:

**Choose → Commit → Focus → Resist → Reflect → Repeat**

The ideal product behavior is that the user spends very little time
inside the application. They open it, commit to a session, leave the app
to do meaningful work, return when the session ends, reflect briefly,
and leave again.

**Build sequencing note:** This PRD is structured so that a strict
subset of the product — the **MVP** — is built and validated first. The
remaining capabilities (**V1 full scope**) are built only after the MVP
validates the core thesis: that people will repeatedly use this
commitment ritual. See Section 7.

------------------------------------------------------------------------

## 2. Problem Statement

Remote professionals often need uninterrupted periods of focused work
but can be pulled away by habitual phone behavior. A common pattern: a
person picks up their phone for a legitimate reason — a call, a piece of
information — and unconsciously drifts into a distracting app instead.
Once inside, they lose awareness of the commitment they made to their
work session.

Do Not Disturb reduces external interruptions (calls, notifications) but
does nothing about the user's own habitual decision to open a
distracting app. Generic app blockers can restrict access, but the
opportunity here is to make that protection feel like support for a
commitment the user voluntarily made, rather than external control.

Deep Work aims to create a deliberate interruption between the user's
impulse to open a distraction and the action of continuing with it —
moving the user from automatic behavior toward conscious decision-making.

------------------------------------------------------------------------

## 3. Product Philosophy

The product should communicate one consistent idea:

> **Your attention is limited. Protect it. Use it to build something
> meaningful.**

The application helps the user keep a promise they made to themselves.
It should never shame the user or imply laziness, unproductivity, or
failure.

The product should always feel like:

> **I made this decision. The app is helping me keep it.**

Never like:

> **The app is forcing me to behave.**

Protection and friction are tools for deliberate decision-making, not
punishment. This distinction should guide every screen, notification,
and piece of copy.

------------------------------------------------------------------------

## 4. Target User

### Primary Persona --- Remote Professional

A professional who performs meaningful knowledge work from home and
needs periods of uninterrupted concentration to complete important
tasks.

### Typical Characteristics

-   Works primarily from home or another environment where phone access
    is easy.
-   Needs focused blocks of time to complete meaningful work.
-   Uses their phone for legitimate work or personal reasons during the
    day.
-   Has distracting applications installed on the phone.
-   Sometimes opens the phone for a specific reason and then
    automatically drifts toward distracting applications.
-   Wants to improve their ability to protect focused work time without
    completely removing access to their phone.

### Core User Need

The user needs a way to deliberately protect a period of time for a
specific outcome while still retaining their phone for legitimate needs.

------------------------------------------------------------------------

## 5. Product Goals & Expected Outcomes

A successful product lets the user:

-   Decide what deserves their attention and commit to a realistic
    amount of focused time.
-   Protect selected distracting applications and reduce unnecessary
    notification interruptions during that time.
-   Work without repeatedly interacting with the app itself.
-   Encounter deliberate friction — rather than a silent block — when
    attempting to access a protected distraction or abandon a session.
-   Complete a session, reflect on it in seconds, and see an honest
    record of what happened (including quit or partially-protected
    sessions).
-   Understand, over time, whether they are getting more consistent at
    protecting focused work.

If the product succeeds, users should complete more sessions, sustain
longer streaks, and report higher goal-accomplishment rates over time.
The product should never claim these measurements *prove* increased
productivity — only that they honestly reflect logged behavior.

------------------------------------------------------------------------

## 6. Success Metrics

Metrics should stay simple and transparent rather than implying
unsupported scientific precision. All of these are tracked from MVP
onward — none require the V1-full-scope work to exist.

-   **Focused Time** (primary) --- total time spent in completed/active
    Deep Work sessions, per the product's defined calculation rules.
-   **Protected Time** (secondary) --- time during which the user's
    configured distractions were actively protected/blocked, per client
    brief Section 19. Calculated as the sum of `protectedDuration`
    across sessions (Section 10) --- never simply equal to
    `actualDuration`, since partially-protected sessions must count only
    the confirmed-protected interval. This must not be presented as a
    scientifically precise "attention preserved" figure — it stays a
    simple, transparent number consistent with Section 15's honest-
    measurement principle.
-   **Goal Accomplishment** (outcome) --- % of completed sessions marked
    Accomplished / Partially / Not accomplished.
-   **Distraction Attempts Blocked** (behavior) --- count of attempts to
    open a protected app during an active session. This is an attempt
    count, never presented as an estimate of lost time.
-   **Deep Work Streak** (consistency) --- consecutive days with at
    least one qualifying session.
-   **Sessions Completed** (secondary) --- count over a selected period.

**MVP validation metrics** (whether the core thesis holds, not just
whether the app works): activation / first protected-session completion
rate, permission enablement rate, protected-session integrity rate,
sessions per active user per week, completed-vs-quit rate, quit-reason
distribution, Week-1 / Week-4 retention, willingness to pay after
repeated use.

------------------------------------------------------------------------

## 7. Scope: MVP vs. V1 Full Scope

Everything in this PRD is built in two tiers. **Build and validate the
MVP tier first.** Do not begin V1-full-scope work until MVP validation
metrics (Section 6) show the core loop is retaining users. This section
is the source of truth for sequencing — the functional requirements in
Section 9 are tagged against it.

### 7.1 MVP --- Build Now

The MVP proves one thing: will people repeatedly use a short commitment
ritual to protect a specific work block from phone distraction? It must
be a complete, trustworthy loop — not a stripped demo — but each
capability is scoped to its simplest honest version.

| # | Capability | MVP depth |
|---|---|---|
| 1 | Deep Work Sessions | Goal entry, duration selection (presets + custom), start/active/completed/quit states, reliable timer surviving lifecycle events |
| 2 | App Blocking | Single saved blocklist, per-session toggle, minimal interruption screen. No categories, schedules, or conditions |
| 3 | Notification Blocking | Single ON/OFF preference, restore prior state on session end |
| 4 | Quick Block | Independent temporary blocking (30 min / 1 hr / 2 hr / custom), does not create a fake session |
| 5 | Quit Friction | Reason required → typed confirmation phrase → 60-second pause |
| 6 | Post-Session Reflection | Goal outcome, distraction count, optional distraction category — ~10 seconds |
| 7 | Focus History | Chronological session list with goal, duration, status, integrity state. Today / Week / Month / simple custom range. Simple week/month directional comparison only |
| 8 | Deep Work Streak | Current + longest streak, subtle display only |
| 9 | Basic Profile & Settings | Name (optional), default duration, default blocked apps, notification preference, daily target (off by default), theme, data view/delete |
| 10 | Session Integrity Reporting | Protected / Partially Protected / Protection Unavailable, stored and shown honestly |

**Precondition, not a build item:** the Android technical feasibility
spike (Section 12) must be completed *before* App Blocking, Notification
Blocking, and Quit Friction are implemented against real APIs. These
three MVP items depend entirely on what the feasibility spike finds is
reliable and Play-compliant — do not architect them from assumption.

### 7.2 V1 Full Scope --- Post-Validation (Client-Requested, Deferred)

These items **are** in the client's original brief — they are part of
his V1, not a suggestion of ours. We're only proposing to sequence them
*after* MVP validation metrics show retention, so the first build stays
small and testable. Nothing here is optional to eventually build; only
the timing is our proposal.

-   **[Confirmed with client]** Weekly and Monthly reports with
    percentage-based comparisons (e.g., "+18% focused time vs last
    week") and a simple, restrained trend chart, as originally specified
    — client's brief describes this as lightweight, not a dense
    dashboard. Sequencing (post-MVP-validation) is our proposal; the
    feature itself is confirmed V1 scope, not an open question.
-   Data export tooling ("if practical," per the client's brief)

### 7.3 Possible V2 / Future Considerations --- Proposed by Us, Not Requested

**None of these appear in the client's brief, in either direction.**
They came entirely from the competitive research (comparing this
product against AppBlock, Freedom, and similar apps), not from the
client. They are flagged here as ideas for a possible future
conversation — not commitments, not scope, and not something the
client has asked to have deferred. Some may actively conflict with the
client's own framing of this as "an Android app... not a
general-purpose productivity suite" (see Section 1) — cross-device
blocking in particular pushes toward exactly the kind of suite he said
he doesn't want.

-   Complex schedules, profiles, contextual rules, location/Wi-Fi
    triggers, advanced block conditions
-   Cross-device (desktop/browser) blocking
-   Cloud sync and accounts
-   Advanced daily-target / habit-tracking behavior beyond the simple
    optional MVP target
-   Elaborate streak mechanics beyond current/longest (e.g., visual
    milestones) — **correction:** this was previously listed in Section
    7.2 as client-requested; the client brief only specifies current +
    longest streak (Section 25) and never mentions milestones or
    elaborate mechanics. It belongs here, not in 7.2. Still no XP,
    badges, coins, or leaderboards at any tier, per the client's
    explicit exclusion (Section 7.4).

**Action before this section is treated as roadmap:** confirm with the
client whether any of these are wanted at all. Until confirmed, treat
this section as a discussion note, not a build target.

### 7.4 Out of Scope --- Any Tier

Excluded from both MVP and V1 full scope, per the client's explicit
brief; would require a distinct product decision and re-scoping to
introduce:

-   AI features, AI coaching, AI-generated insights, chatbot
-   Task management, calendar, notes, journaling
-   Points/XP, badges, gamified rewards
-   Website blocking (as opposed to app blocking)
-   Social features, leaderboards, collaboration

The architecture may leave room for future intelligence features (see
Section 19), but AI is not part of the user experience at any tier
covered by this PRD.

------------------------------------------------------------------------

## 8. Core User Flow

**Choose** --- User opens the Focus tab and taps *Start Deep Work*.

**Commit** --- User defines what deserves their attention, selects a
duration, chooses which saved blocked apps apply to this session, and
begins.

**Focus** --- Timer runs while the user works. The session survives
normal app lifecycle events and needs no interaction from the user.

**Resist** --- Attempting to open a protected app triggers a minimal
interruption reminding the user of their commitment. Attempting to quit
triggers deliberate quit friction (Section 9.5).

**Reflect** --- On completion (automatic at the planned duration), the
user records goal outcome, distraction count, and optionally what
distracted them — in ~10 seconds.

**Repeat** --- User returns to Focus and can start another session.

This entire loop is delivered in the MVP tier (Section 7.1). Nothing in
V1 full scope changes the loop itself — it only adds depth to
reporting, blocking rules, and personalization.

------------------------------------------------------------------------

## 9. Functional Requirements

Each subsection is tagged **[MVP]** or **[V1 full scope]**. Where a
capability has both an MVP depth and a later V1-full-scope extension,
that split is called out explicitly.

### 9.1 Deep Work Session — **[MVP]**

The user must be able to enter a session goal, select a duration,
select protected apps, start the session, view remaining/elapsed time,
and end it via the completion or quit flow.

The timer must accurately track elapsed time and persist session state
through relevant Android lifecycle events.

Session states: **Not Started, Active, Completed, Quit**, and
**Interrupted/Recovery** where necessary.

------------------------------------------------------------------------

### 9.2 App Blocking — **[MVP]**

The user maintains a simple list of apps to protect during Deep Work.
During an active session, selected apps are unavailable per the
confirmed Android implementation (Section 12 — feasibility spike
completed).

**Confirmed mechanism (post-spike):** `AccessibilityService`, listening
for foreground window-change events on the user's selected packages,
followed by a Home redirect (`GLOBAL_ACTION_HOME`) away from the
blocked app. Before the user can enable this in Android Settings, the
app must show a standalone, prominent in-app disclosure explaining what
the service observes and why, and require affirmative consent — this
is separate from the general Privacy Policy (see Section 13).

**Data minimization boundary (non-negotiable, both for Play policy and
user trust):** the service reads only foreground app/package identity
events — it must never read, log, or transmit on-screen text, notification
content, typed input, messages, passwords, or any other content within
another app. Disclosure copy must state this limit explicitly, e.g.:

> **We use Accessibility access only to detect when a selected
> distracting app is opened during an active session, and to return you
> to your Home screen.** We do not read screen content, messages, or
> anything you type.

After the redirect, the app brings itself forward and shows the
minimal, non-punitive interruption screen, e.g.:

> **Your attention is protected.**\
> You chose to give this time to your work.

followed by a single button, **Back to Deep Work** (client brief
Section 11). **This screen has no quit option** --- quitting is started
only from inside the active session (Section 9.5), never from the
interruption screen. The tone stays non-punitive: the screen reminds the
user of their own commitment.

**Honest limitation (must be reflected in copy):** this is
user-authorized focus support, not enterprise-grade lockout. A blocked
app may render briefly before the redirect completes, and rapid
repeated launches cannot be promised a mathematically zero bypass rate.
Product copy must never claim the block is impossible to bypass.

**Known device-security edge case:** on Android 16/API 36+, the app can
observe Android's "Advanced Protection Mode" through
`AdvancedProtectionManager`. Accessibility enabled/connected state remains
the source of truth: AAPM alone does not make protection unavailable. If AAPM
is on and the service is no longer enabled or connected, the app reports
protection as unavailable with a clear explanation. No workaround is
attempted; only the user can change the device security setting. This is a
documented, accepted limitation, not a build blocker — see Section 12.

*Possible future extension (Section 7.3, not requested by client):*
categories, schedules, conditional rules, location/Wi-Fi triggers. Not
required to validate the MVP thesis, and not currently part of the
client's brief — see Section 7.3 before treating this as planned work.

------------------------------------------------------------------------

### 9.3 Quick Block — **[MVP]**

Temporary app blocking without starting a Deep Work session.

Suggested durations: 30 min / 1 hour / 2 hours / Custom, capped at 24
hours. Because there is no early-cancellation, an accidental long block
would otherwise be severe --- 24 hours is the working cap pending client
confirmation of the client's own upper bound (he referenced 30 days in
the app he showed as a reference; ours is deliberately narrower given
we have no exit).

Quick Block is conceptually separate from Deep Work sessions and must
not create a fake session record.

Multiple Quick Blocks can be active at the same time. Each one captures
its own selected-app snapshot and expiry when it starts, so starting a
later Quick Block never changes an earlier one. A Quick Block may also
overlap with a Deep Work session. If more than one active Quick Block
includes the same app, the app stays blocked until the last applicable
Quick Block expires.

**Early cancellation — confirmed with client, resolved:** there is no
in-app early-cancellation for an active Quick Block, by deliberate
client design. The client's own reasoning: the commitment should be
hard to break casually, and the protection against *accidental* blocks
belongs at the moment of starting the block, not as an escape hatch
afterward. Concretely: selecting a duration and confirming uses a
**slide-to-block gesture** (not a single tap) specifically so a block
cannot be started by mistake. Once active, there is no Quit-Friction-style
exit flow for Quick Block — this replaces the earlier proposed
lighter-weight Quit Friction pattern, which is no longer scope.

**Interruption screen for Quick Block:** when an app is blocked by a
Quick Block, the screen tells the user why --- Quick Block is on and they
chose it themselves (proposed copy, not final: "Quick Block is on. You
chose to block this app until HH:MM.") --- with a single button back to
Home and no exit option. If an app is held by both a Deep Work session
and a Quick Block, the Deep Work interruption screen (Section 9.2) takes
priority (client decision). If the app is held only by a Quick Block,
the Quick Block screen is shown, even during a session, because it
explains the real reason.

**Honest platform caveat (do not build around, just document):**
force-stopping the app from Android system settings will end an active
block, the same as it does for a Deep Work Session (Section 9.5) — this
is standard Android behavior, not something the app can or should
prevent. It is not an in-app "cancel" affordance and should not be
treated as one; no UI should make this path discoverable or easy.

------------------------------------------------------------------------

### 9.4 Notification Protection — **[MVP]**

A single preference: **Block notifications during Deep Work --- ON/OFF.**

**Confirmed mechanism (post-spike):** Android DND (Do Not Disturb)
policy access. This suppresses interruptions while retaining messages
in the notification shade (nothing is deleted or hidden permanently)
and restores the user's prior DND state when the protected period ends
— matching the "honest, non-punitive" principle the same way App
Blocking does.

------------------------------------------------------------------------

### 9.5 Quit Friction — **[MVP]**

Quitting an active session requires deliberate action:

1.  User must enter a reason ("Why are you quitting?") — required, not
    skippable.
2.  User must type the exact confirmation phrase
    **`I WANT TO QUIT THIS SESSION`** before *Continue* becomes enabled.
    Copy/paste should not be the primary interaction path.
3.  A 60-second countdown follows before *Quit Session* becomes
    available.

Purpose: interrupt impulsive quitting, not punish the user.

On successful quit, store: session start time, planned duration, actual
duration, goal, quit reason, quit timestamp, blocked-app attempt count,
and other relevant session events. A quit session appears in History but
is not counted as a completed session.

**Validate before full build:** test this flow in isolation with 8–12
target users before committing to full implementation — the research
flags this as the product's most distinctive mechanic and its biggest
UX risk (it must read as supportive friction, not as being trapped).

------------------------------------------------------------------------

### 9.6 Post-Session Reflection — **[MVP]**

~10 seconds, not journaling.

**Did you accomplish your goal?** Accomplished / Partially / Not
accomplished.

**How many times did you get distracted?** 0 / 1 / 2--3 / 4+.

**What pulled your attention away?** (optional) Phone / Social media /
Messages / Other apps / People / Thoughts / Other.

------------------------------------------------------------------------

### 9.7 History & Reports — **[MVP]** core, **[V1 full scope]** extensions

**MVP:** Filters: Today / Week / Month / simple custom range. Core
metrics per view: Focused Time, Protected Time, Sessions, Goal
Completion, Distraction Attempts, Average Session Length where
applicable. Simple directional
week/month comparison only (e.g., "up from last week"). Interface stays
visually restrained — not a dense analytics dashboard.

**V1 full scope (client-requested, confirmed):** percentage-based
week/month comparisons and a simple trend chart, as originally
specified by the client and confirmed in scope, plus data export
tooling (Section 7.2). Sequencing after MVP validation remains our
proposal, not a scope reduction. No custom analytics builder is
required at any tier.

------------------------------------------------------------------------

### 9.8 Streak — **[MVP]**

Show **Current Streak** and **Longest Streak**. A day counts when the
user completes at least one qualifying Deep Work session. Rewards
consistency of protecting attention, not app usage — no XP, levels,
coins, badges, or leaderboards at any tier.

------------------------------------------------------------------------

### 9.9 Profile & Settings — **[MVP]**

Kept intentionally small: name, optional profile picture, daily focus
target (**off by default**), theme, default session duration, default
goal behavior, default blocked apps, notification protection preference,
manage blocked apps, Quick Block defaults, view/export data where
practical, delete data/account, Privacy Policy, Terms, app version.

------------------------------------------------------------------------

## 10. Data Model

The app should be structured around persistent session records. A Deep
Work session should minimally store:

```
Session
- id
- createdAt
- startedAt
- plannedDuration
- endedAt
- actualDuration
- status: completed | quit | interrupted/recovered
- goal
- goalOutcome: accomplished | partial | not_accomplished
- distractionCount
- distractionCategories
- quitReason
- blockedApps
- notificationProtectionEnabled
- integrityState: protected | partially_protected | protection_unavailable
- protectedDuration
```

**`protectedDuration` calculation (Protected Time source field):**
recorded independently of `actualDuration` because they diverge whenever
protection is interrupted mid-session:

-   `integrityState = protected` --- `protectedDuration = actualDuration`
    (protection mechanism confirmed active for the full session).
-   `integrityState = partially_protected` --- `protectedDuration` = the
    sum of time intervals during which the blocking/notification
    mechanism was confirmed active, based on continuous permission/
    service health checks (Section 15). This will be less than
    `actualDuration`.
-   `integrityState = protection_unavailable` --- `protectedDuration = 0`.

**Protected Time** (Section 6) = sum of `protectedDuration` across the
selected reporting period. This is the "clearly documented calculation"
required by the client brief (Section 19) and must never be approximated
or backfilled from `actualDuration` alone.

**Terminology note (post-spike):** `integrityState` above is the
per-session, product-facing state shown in History/Reports. The
underlying real-time signal the blocking/notification mechanisms
report (confirmed post-spike as `ACTIVE` / `DEGRADED` / `UNAVAILABLE`
health checks) is what `integrityState` and `protectedDuration` are
computed from — the two vocabularies describe the same continuum at
different layers and must stay consistent, not diverge.

This data model is unchanged across MVP and V1 full scope. Exact
database technology is left to the developer. Core functionality must
work reliably offline.

------------------------------------------------------------------------

## 11. Non-Functional Requirements

**Reliability** --- Core session functionality must survive app
backgrounding, screen locking, device rotation, process recreation,
device restart (where technically feasible), and relevant battery-saving
conditions. The app must never silently reset an active session.

**Offline Operation** --- Core functionality must work offline.

**Privacy** --- Collect only data required for core functionality.
Session and blocking data should stay local to the device unless a
future feature specifically requires sync. Notification content and
app-usage data must not be sent to a server unnecessarily.

**Honest Measurement** --- The app must not claim protection occurred
when the required mechanism was unavailable (see integrity states,
Section 10 and 15).

These apply at the MVP tier and are not relaxed for V1 full scope.

------------------------------------------------------------------------

## 12. Technical Feasibility — Spike Completed

**Status: resolved, not a gate anymore.** A disposable feasibility
prototype was built and manually tested on real devices (`realme`,
`vivo`, `OPPO`, `OnePlus`, `samsung`), covering screen-lock survival,
backgrounding, reboot recovery, force-stop behavior, battery saver,
long idle/Doze, and DND notification protection. Full evidence lives in
`feasibility_conclusion.md`, which this section summarizes.

**Confirmed decision:** use `AccessibilityService` (foreground
window-change detection + `GLOBAL_ACTION_HOME` redirect) for App
Blocking, and Android DND policy access for Notification Protection —
see Sections 9.2 and 9.4 for the confirmed behavior. An earlier
`UsageStatsManager` + overlay approach was tested and rejected: it
detected target apps late or inconsistently on modern devices.

**Known, accepted limitations (documented, not blockers):**
- `AccessibilityService` requires explicit user consent via an in-app
  disclosure before Android Settings (Section 13), and carries Google
  Play disclosure/Data-safety requirements before submission.
- On Android 16/API 36+, the app observes user-enabled "Advanced Protection
  Mode". If AAPM is on and Accessibility is no longer enabled or connected,
  it honestly reports protection as unavailable with no in-app workaround
  (Section 9.2).
- Force-stopping the app halts protection; the app does not attempt to
  silently self-restart without the user re-enabling Accessibility —
  this is expected Android behavior, not a defect.
- Battery-optimization settings are not uniform across OEMs (e.g. a
  vivo-specific "Allow background usage" toggle is a separate control
  from Android's standard battery-exemption check) — OEM-specific
  onboarding guidance must be advisory and kept separate per-brand,
  never inferred from the standard Android check alone.

**Still pending, tracked as fast-follow validation, not a build
blocker:** POCO/Xiaomi-ecosystem device testing, Manufacturer Setting
Drift results (24–48 hour passive monitoring) on all tested devices,
and real-device confirmation that `AdvancedProtectionManager` detection
behaves as expected on an actual Android 16/API 36+ device. `feasibility_conclusion.md`
is the source of truth for these — update it, not this PRD, as further
evidence comes in.

**Google Play submission checklist for the Accessibility-based
approach** (required before any Play-distributed build, not before
starting the build itself):

1. An accurate Accessibility API declaration in Play Console describing
   the narrow, non-accessibility use case.
2. The prominent in-app disclosure + affirmative consent flow (Section
   9.2/13) — must be shown and demonstrable independently of the general
   Privacy Policy.
3. An accurate Data Safety form, Privacy Policy, and Play listing
   explanation specifically describing the narrowly-scoped focus-blocking
   use — not generic boilerplate.
4. A review video for Play submission showing: the disclosure screen,
   the consent step, the permission grant flow, the refusal/decline
   path, and the core blocking feature working.
5. The app must **not** declare itself an accessibility tool — its
   primary purpose is not serving users with disabilities, and
   misdeclaring it would itself violate policy. Confirm current policy
   before submission: https://support.google.com/googleplay/android-developer/answer/10964491

------------------------------------------------------------------------

## 13. Permission & Failure Handling — **[MVP]**

Request permissions when they become necessary, not all at first
launch. Explanations should connect directly to the feature, e.g.:

> **To protect your attention**\
> This app needs permission to detect when a selected distraction app is
> opened during Deep Work.

**Accessibility permission specifically** requires more than this
inline explanation: a standalone, prominent in-app disclosure screen —
separate from the general Privacy Policy — describing exactly what the
service observes (app-window changes) and why, with affirmative user
consent required before Android Settings opens. This is both a Google
Play requirement and a trust requirement given how sensitive this
permission is.

If a required permission is disabled, the app must not pretend
protection is active — it should clearly state protection is
unavailable and route the user to the relevant Settings screen.
Permission state must be re-checked when the user returns from
Settings, and (for Accessibility specifically) after re-enabling, the
app should wait for a confirmed service-connected signal rather than
assuming the Settings toggle took effect instantly.

------------------------------------------------------------------------

## 14. Key Edge Cases — **[MVP]**

The product must explicitly define behavior for: screen locked during a
session, phone reboot, app force-stop, battery saver, user changes
system time, time zone changes, uninstall/reinstall, required permission
disabled mid-session, blocking service stops, background execution
restrictions, user-enabled Android "Advanced Protection Mode" (detected via
`AdvancedProtectionManager` on Android 16/API 36+) coinciding with lost
Accessibility access, and attempts to open blocked apps via
other surfaces (notification shade, recents, app search, widgets, split
screen, picture-in-picture, deep links — coverage here is dependent on
the confirmed `AccessibilityService` approach and should be verified
per surface during build, not assumed).

Goal: robust protection while remaining within Android platform and
Google Play rules. These must be handled correctly in the MVP — they are
not deferred, because they determine whether the integrity states
(Section 15) can be trusted.

------------------------------------------------------------------------

## 15. Session Integrity — **[MVP]**

A session must never be presented as fully protected if the protection
mechanism was actually unavailable (e.g., blocking permission disabled,
notification protection failed, a required service stopped, background
execution was restricted). The system should record the appropriate
integrity state (Section 10) so reports remain trustworthy. Prioritize
honest measurement over impressive-looking statistics.

------------------------------------------------------------------------

## 16. UX & Visual Direction

The product should feel dark, monochrome, minimal, calm, high-contrast,
and typography-led — a quiet digital room for work.

**Use:** large empty spaces, strong typography, simple layouts, few
cards, few icons, minimal borders, subtle transitions.

**Avoid:** dashboard overload, excessive cards, large colorful charts,
gamification-heavy visuals, constant animations, motivational quote
feeds, unnecessary illustrations, gradients, visual clutter.

This direction applies at the MVP tier; V1-full-scope reporting
extensions must stay within the same restraint.

------------------------------------------------------------------------

## 17. Navigation — **[MVP]**

Four bottom-navigation tabs:

1.  **Focus** --- home screen and Deep Work entry point (primary
    destination)
2.  **Block** --- blocked apps and Quick Block
3.  **History** --- sessions, statistics, streak, reports
4.  **Profile** --- personalization and settings

Navigation structure does not change between MVP and V1 full scope —
V1 additions live inside these same four tabs.

------------------------------------------------------------------------

## 18. Product Constraints

1.  Build MVP first; do not begin V1-full-scope work before MVP
    validation metrics (Section 6) show retention.
2.  V1 stays narrow — no scope creep toward a general productivity
    suite.
3.  Do not introduce AI in V1.
4.  Prefer simple, maintainable architecture.
5.  Do not collect unnecessary user data.
6.  Do not claim metrics that aren't supported by actual data.
7.  Do not sacrifice Android/Google Play compliance for stronger
    blocking.
8.  Do not silently fail when protection becomes unavailable.
9.  Do not optimize for time spent inside the app.

> **Less time in the app. More meaningful time in the user's work.**

------------------------------------------------------------------------

## 19. Future Direction --- Not V1

Future versions may introduce an intelligence layer: AI-generated focus
insights, identification of high-focus periods and common distraction
patterns, personalized session recommendations, natural-language
questions over historical focus data, and smart blocking
recommendations. All intentionally excluded from MVP, V1 full scope,
and the proposed future considerations alike (Section 7.4).

------------------------------------------------------------------------

## 20. Open Questions / Decisions to Validate

1.  Which Android versions will be supported? — **resolved.** `minSdk`
    30 (Android 11), matching the oldest device the spike actually
    tested on; target/compile SDK track the latest stable at build
    time (tech doc Section 4).
2.  Which Android APIs give reliable app-blocking on the target devices?
    — **resolved.** `AccessibilityService` + `GLOBAL_ACTION_HOME`
    (Section 12).
3.  Is `AccessibilityService` required, and is that use Play-policy
    compliant? — **resolved.** Required; compliant given proper
    disclosure, consent, and Data-safety declaration (Sections 12–13).
4.  How should behavior differ across major OEMs? — **mostly resolved.**
    Confirmed passing on realme, vivo, OPPO, OnePlus, Samsung; Xiaomi/POCO
    testing still pending (Section 12).
5.  What happens after force-stop or reboot? — **resolved.** Reboot
    recovers via boot receiver; force-stop halts protection until the
    user manually re-enables Accessibility (Section 12).
6.  How should screen locking affect an active session? — **resolved.**
    Confirmed to survive screen lock in testing (Section 12).
7.  How should the product behave when protection is partially
    unavailable? — **resolved at the mechanism level** (truthful
    `ACTIVE`/`DEGRADED`/`UNAVAILABLE` health reporting, Section 15);
    the exact partial-protection interval math for `protectedDuration`
    (Section 10) still needs to be validated against real health-check
    data during build.
8.  What exactly qualifies a session for streak purposes?
9.  What exactly counts toward Focused Time?
10. What evidence will later determine whether users find the product
    valuable?
11. Does the quit-friction flow (Section 9.5) read as supportive or
    controlling to target users — to be answered by the pre-build
    validation test before full implementation?

Items 8–11 should still be resolved through user testing, not
assumption. Items 1–7 were the feasibility-spike gate (Section 12) —
6 of 7 are now resolved; item 1 (target Android version range) and the
remaining OEM/AAPM validation noted in Section 12 are the only pieces
still open, and none of them block starting the build.

------------------------------------------------------------------------

## 21. Product North Star

The application exists to protect a scarce resource: **attention**. The
user chooses the work and the time; the app protects the commitment; the
user does the meaningful work; the app records what honestly happened.
Then the user does it again.

**Protect your attention. Do meaningful work.**
