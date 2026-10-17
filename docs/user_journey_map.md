# Deep Work --- Day 3: User Journey Map

**Product:** Deep Work\
**Scope:** MVP-first\
**Purpose:** Map user behavior, decisions, outcomes, and recovery paths
before screen design and implementation.

## 1. User Persona

### Primary Persona --- Remote Professional

The primary user wants uninterrupted time to work on something
meaningful and needs help protecting that commitment from self-initiated
phone distractions.

## 2. Core Journey

**Choose → Commit → Focus → Resist → Reflect → Repeat**

The entire loop is part of the MVP.

## 3. Detailed User Journey

### One-Time Setup — Accessibility Consent

Required once, before the first time App Blocking is actually needed
(first Deep Work Session or Quick Block with blocked apps selected) ---
not at first app launch (PRD Section 13).

→ User selects blocked apps for the first time\
→ App shows a standalone, prominent in-app disclosure screen: what the
Accessibility service observes (app-window changes) and why\
→ User must give affirmative consent before proceeding

**Consent given:**

→ App opens Android Accessibility Settings\
→ User manually enables the Deep Work Accessibility Service\
→ User returns to Deep Work\
→ App waits for a confirmed service-connected signal (not just the
Settings toggle) before showing protection as available (PRD Section 13)

**Consent declined:**

→ User can still use Deep Work Sessions and Quick Block for timing/goal
tracking, but App Blocking is shown as unavailable\
→ User can revisit this disclosure later from Settings to grant consent

### Choose

→ User opens Deep Work\
→ User goes to the Focus tab\
→ User decides they want to dedicate time to meaningful work\
→ User taps **Start Deep Work**

**Result:** User enters session setup.

### Commit

→ User defines what they want to accomplish\
→ User chooses a duration\
→ User chooses which saved blocked apps apply to this session\
→ User starts the session

**Result:** Session becomes **Active**.

### Focus

→ User leaves Deep Work\
→ User works on the chosen goal\
→ Timer continues running\
→ User does not need to interact with Deep Work during normal work

The session should survive normal lifecycle events such as backgrounding
and screen locking.

### Resist

→ User tries to open a protected app\
→ Deep Work's Accessibility service detects it and redirects the user
Home, then Deep Work brings itself forward to show the interruption
screen (PRD Section 9.2)\
→ The screen reminds the user of their commitment and offers a single
button: **Back to Deep Work**\
→ There is **no quit option on this screen**

**Return path**

→ User taps **Back to Deep Work**\
→ User goes back to work\
→ Session remains **Active**

**Quit path (separate trigger, not from the interruption screen)**

→ User opens the active session inside Deep Work and chooses to quit\
→ Quit Friction begins (Section 4)

**If the app is also held by a Quick Block:** the Deep Work interruption
screen takes priority. If the app is held *only* by a Quick Block, the
Quick Block screen is shown instead (Section 7).

## 4. Quit Friction

→ User provides a required reason\
→ User types `I WANT TO QUIT THIS SESSION`\
→ 60-second countdown begins\
→ User can reconsider and return\
→ After the countdown, Quit Session becomes available\
→ User deliberately confirms

**Result:** Session becomes **Quit**.

A quit session appears in History but is not counted as a completed
session.

### Early Goal Completion

If a user commits to 3 hours but believes they accomplished the goal
after 2 hours, they can deliberately end the session early through the
same Quit Friction process.

If they confirm the quit, the session remains **Quit**, and Reflection
can record **Goal Outcome = Accomplished**.

## 5. Reflect

After the session ends, the user records:

**Goal outcome** - Accomplished - Partially - Not accomplished

**Distraction count** - 0 - 1 - 2--3 - 4+

**Optional distraction source** - Phone - Social media - Messages -
Other apps - People - Thoughts - Other

Target interaction: approximately 10 seconds.

## 6. Repeat

→ Reflection finishes\
→ Session appears in History\
→ User returns to Focus\
→ User can start another session

## 7. Quick Block (Independent Flow)

Quick Block is a distinct mode from Deep Work Sessions --- it is entered
from the **Block** tab, not the Focus tab, and never creates a session
record (PRD Section 9.3).

→ User goes to the Block tab\
→ User selects **Quick Block**\
→ User selects a duration: 30 min / 1 hour / 2 hours / Custom, capped
at 24 hours (PRD Section 9.3)\
→ User confirms with a **slide-to-block gesture** (not a single tap) ---
this deliberate gesture is the mistake-prevention mechanism, confirmed
with the client in place of any exit flow (PRD Section 9.3)

**Result:** Selected apps become unavailable for the chosen duration. No
Deep Work session is created, and nothing appears in Focus History as a
session (PRD Section 9.3).

→ If the user attempts to open a blocked app during this period, a
Quick Block interruption screen is shown that tells the user *why* the
app is blocked --- Quick Block is on, and they chose it themselves
(proposed copy: "Quick Block is on. You chose to block this app until
HH:MM.") --- with a single button back to Home and **no exit option**
(PRD Section 9.3)\
→ The blocking period ends automatically once the duration elapses\
→ Selected apps become available again

**Early cancellation --- confirmed with client, resolved:** there is no
in-app early-cancellation for an active Quick Block, by deliberate
client design. The client's reasoning: protection against a mistaken
block belongs at the moment of starting it (the slide gesture above),
not as an escape hatch afterward. There is no Quit-Friction-style exit
flow for Quick Block — this replaces the earlier proposed
lighter-weight friction pattern, which is no longer scope.

**Honest platform caveat (documented, not designed around):**
force-stopping the app from Android system settings will end an active
block, the same as it does for a Deep Work Session. This is standard
Android behavior, not an in-app "cancel" affordance, and no UI should
make this path discoverable or easy.

## 8. Session Status vs Goal Outcome

These are separate dimensions.

### Session Status

-   Not Started
-   Active
-   Completed
-   Quit
-   Interrupted / Recovery

### Goal Outcome

-   Accomplished
-   Partially
-   Not accomplished

Possible combinations:

  -----------------------------------------------------------------------
  Session Status          Goal Outcome            Example
  ----------------------- ----------------------- -----------------------
  Completed               Accomplished            Planned session ends
                                                  and goal was
                                                  accomplished

  Completed               Partially               Planned session ends
                                                  but goal was only
                                                  partly accomplished

  Completed               Not accomplished        Planned session ends
                                                  but goal was not
                                                  accomplished

  Quit                    Accomplished            User ends early after
                                                  believing the goal is
                                                  already accomplished

  Quit                    Partially               User ends early after
                                                  partial progress

  Quit                    Not accomplished        User ends early without
                                                  accomplishing the goal
  -----------------------------------------------------------------------

**Important:** Session Status describes what happened to the session.
Goal Outcome describes the user's reported result.

## 9. Natural Completion

→ Timer reaches planned duration\
→ Session becomes **Completed**\
→ User enters Reflection\
→ User records goal outcome\
→ User records distraction count\
→ User optionally records distraction source\
→ Session is stored in History

## 10. Edge Cases & Recovery

### Phone locked

→ Session remains active\
→ Timer continues correctly\
→ Protection should continue if the underlying Android mechanism
supports it\
→ After unlock, session state remains correct

### Permission revoked during active session

→ Deep Work detects protection is unavailable\
→ Session enters **Interrupted / Recovery** as appropriate\
→ App does not pretend protection is active\
→ User is informed\
→ User can be directed to Android Settings\
→ Permission state is re-checked on return

### Android Advanced Protection Mode enabled (Android 16+, API 36)

→ User enables Android's device-wide "Advanced Protection Mode" in
system security settings\
→ Deep Work detects the setting via `AdvancedProtectionManager` on API 36+\
→ Accessibility enabled/connected state remains the capability signal\
→ If AAPM is on and the service is no longer enabled or connected, protection
is shown as unavailable with a clear explanation that a device security
setting is the cause --- not a bug, not something Deep Work can restore on its own\
→ There is no in-app workaround; the user would need to disable
Advanced Protection Mode themselves to restore blocking (PRD Section
9.2)

### App/process killed

→ Persisted session information is used to determine previous state\
→ App attempts recovery rather than silently starting over\
→ Recovered/interrupted state is shown as appropriate\
→ Protection availability is checked before claiming protection

### Phone reboot

→ Device restarts\
→ Deep Work checks whether an active session existed\
→ Attempts to recover session state\
→ Checks whether protection mechanisms are available\
→ If protection can resume reliably, recover the session\
→ Otherwise mark **Interrupted / Recovery**

Exact reboot behavior requires Android feasibility validation.

### Battery saver / background restrictions

→ Android may restrict background behavior\
→ Deep Work detects when required protection is unavailable\
→ It must not silently claim the session was fully protected\
→ Appropriate integrity state is recorded

### Alternate ways to open protected apps

Protection must be considered across: - Notification shade - Recents -
App search - Widgets - Split screen - Picture-in-picture - Deep links

These require technical feasibility validation.

## 11. Session Integrity

A session must never be presented as fully protected when the protection
mechanism was unavailable.

Integrity states: - Protected - Partially protected - Protection
unavailable

## 12. Success Scenarios

### Scenario 1 --- Full success

→ User commits\
→ Works for the planned duration\
→ No distraction attempts\
→ Session = Completed\
→ Goal = Accomplished

### Scenario 2 --- Successful despite distractions

→ User commits\
→ Attempts a protected app\
→ Deep Work interrupts\
→ User returns to work\
→ Session completes\
→ User records distraction count and goal outcome

### Scenario 3 --- Goal accomplished before planned duration

→ User commits to 3 hours\
→ Believes goal is accomplished after 2 hours\
→ Chooses to end the session\
→ Completes Quit Friction\
→ Confirms\
→ Reflection records Goal = Accomplished

**Outcome:** Quit + Accomplished

### Scenario 4 --- User abandons the session

→ User chooses Quit\
→ Provides reason\
→ Confirms Quit Friction\
→ Session = Quit\
→ Reflection records actual goal outcome

## 13. Journey Success Criteria

1.  User can clearly decide what deserves attention.
2.  User can make a deliberate time commitment.
3.  Selected distractions are protected when technically and policy-wise
    possible.
4.  User can return from distraction attempts.
5.  Quitting requires deliberate action.
6.  Sessions do not silently reset.
7.  Protection failures are communicated honestly.
8.  Reflection takes only a few seconds.
9.  History accurately records what happened.
10. User can start another session without unnecessary app interaction.

## 14. MVP Boundary

The journey covers the MVP-first product:

-   Deep Work Sessions
-   App Blocking
-   Quick Block
-   Notification Protection
-   Quit Friction
-   Post-Session Reflection
-   History
-   Streak
-   Basic Profile / Settings
-   Session Integrity Reporting

V1 full-scope reporting extensions remain deferred until MVP validation.

## 15. What This Document Does Not Define

This journey map does not define: - Final UI layouts - Wireframes -
Pixel-level design - Android architecture - Database implementation -
Exact Android blocking implementation - Final technical solution for
every feasibility risk

Those come later.

## 16. Day 3 Output Chain

**Product Understanding → Research → User Journey Map → Screen Map →
Wireframes → Technical Design → Implementation → Testing & Validation**

## Final Core Model

``` text
                    CHOOSE
                      ↓
                   COMMIT
                      ↓
                    FOCUS ────────────────────┐
                      ↓                       │
                   RESIST                     │
                      ↓                       │
        blocked-app screen shown              │
        (no quit option here) ──▶ RETURN ─────┘

     User can separately choose to quit from inside
     an active session at any point during FOCUS:
                    FOCUS
                      ↓
              User chooses to quit
                      ↓
               QUIT FRICTION
                      ↓
                   REFLECT
                      ↓
                   REPEAT
                      ↓
                   FOCUS
```

**Product principle:**

> The user chooses the work.\
> The user chooses the time.\
> Deep Work protects the commitment.\
> Deep Work records what actually happened.\
> The user decides what to do next.
