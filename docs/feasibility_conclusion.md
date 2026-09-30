# Deep Work Android Feasibility Conclusion

**Status:** Evidence handoff for product architecture
**Last updated:** 2026-09-26
**Scope:** Disposable feasibility spike only. This is not a production design,
Play approval, or a claim of universal Android compatibility.

## 1. Decision

Use an `AccessibilityService` for selected-app blocking in the Deep Work
product. Do not use `UsageStatsManager` plus an application overlay as the
primary blocking mechanism.

The selected method worked in the completed manual lifecycle tests on the
tested device sample. It detected the configured YouTube package and used
`GLOBAL_ACTION_HOME` to return the user to Home.

## 2. Selected Implementation

### App blocking

1. The user explicitly enables the Deep Work Accessibility Service in Android
   Settings after seeing an in-app disclosure and giving consent.
2. A session stores the user-selected package names and marks protection as
   wanted.
3. `AccessibilityService` listens for `TYPE_WINDOW_STATE_CHANGED` and
   `TYPE_WINDOWS_CHANGED` events.
4. When an event belongs to a configured blocked package, it calls
   `performGlobalAction(GLOBAL_ACTION_HOME)` immediately.
5. The implementation logs `APP_DETECTED` and then either `BLOCK_ENFORCED` or
   `BLOCK_ENFORCEMENT_FAILED`.

`GLOBAL_ACTION_HOME` performs the equivalent of pressing the Android Home
button. It is a redirect away from the blocked app, not enterprise package
suspension.

### Health and recovery

- Keep a clearly labelled foreground service during an active protection
  session. It records service health and a 30-second heartbeat.
- Persist the intended protection state and selected packages locally before
  starting protection.
- Use `BOOT_COMPLETED` to restart foreground health monitoring after reboot
  when a session was active.
- Treat Accessibility Service state as the source of truth for app-blocking
  capability. If it is disabled, report protection as unavailable or degraded;
  never continue claiming that blocking is active.
- Use Android DND policy access for notification-interruption protection. It
  suppresses interruptions while retaining messages in the notification shade,
  then restores the prior DND state when the user stops protection.

### Do not carry forward from the rejected pilot

- Do not make `UsageStatsManager` polling the primary app detector.
- Do not use a full-screen `TYPE_APPLICATION_OVERLAY` as the blocker.
- Do not depend on a partial wake lock to keep continuous heartbeats during
  screen lock or Doze.

The rejected path could detect a target app late or only after the spike was
reopened on some modern devices. The Accessibility implementation removed that
observed functional problem in the tested scenarios.

## 3. Tested Devices

| Manufacturer | Model | Android | Current evidence |
|---|---|---:|---|
| realme | RMX2061 | 11 | All tests passed; Manufacturer Setting Drift remains pending. |
| realme | RMX3840 | 16 | All tests passed; Manufacturer Setting Drift remains pending. |
| vivo | V2509 | 15 | All tests passed; Manufacturer Setting Drift remains pending. |
| OPPO | CPH1945 | 11 | All tests passed; Manufacturer Setting Drift remains pending. |
| OnePlus | CPH2487 | 16 | All tests passed; Manufacturer Setting Drift remains pending. |
| POCO / Xiaomi ecosystem | Pending | Pending | Not yet tested |
| samsung | SM-A528B | 14 | All tests passed; Manufacturer Setting Drift remains pending. |

Each result applies only to the listed model, Android version, installed build,
and onboarding settings. POCO testing is useful Xiaomi/HyperOS ecosystem
coverage, but must be recorded as POCO rather than as proof for every Xiaomi
model.

## 4. Test Outcomes To Date

The lifecycle scenarios below were manually performed and reported as
functionally successful on the current tested device sample. Available Vivo
and OPPO Long Idle exports also contain the expected event evidence.

| Test | Method and pass condition | Current result |
|---|---|---|
| Basic selected-app blocking | Open configured YouTube package; Accessibility event causes `GLOBAL_ACTION_HOME` | PASS on the tested sample |
| Accessibility revoked mid-session | Disable the Accessibility Service while monitoring and confirm honest unavailable state | PASS on the tested sample |
| Screen-lock survival | Lock, wait, unlock, then open YouTube before opening Deep Work | PASS on the tested sample |
| Backgrounding for 15 minutes | Leave Deep Work in the background, then open YouTube | PASS on the tested sample |
| Reboot recovery | Reboot without opening Deep Work, then open YouTube | PASS on the tested sample |
| Force-stop behavior | Force stop halts protection; user manually restores Accessibility and monitoring | PASS as expected Android behavior |
| Battery Saver | Enable Battery Saver for 15 minutes, then open YouTube | PASS on the tested sample |
| Long Idle / Doze | Airplane mode, unplugged, locked, still, untouched for 2+ hours, then open YouTube | PASS on the tested sample |
| DND notification protection | Enable DND protection, send test notification, then restore | PASS on the tested sample |
| Manufacturer Setting Drift | Normal daily use for 24-48 hours, then re-check required settings and block | IN PROGRESS on current devices |


### Long Idle evidence

- **vivo V2509, Android 15:** monitoring began at 10:16 and YouTube was
  detected and enforced at 12:19 after more than two hours. Recorded
  heartbeats reported `accessibility_service_active=true`.
- **OPPO CPH1945, Android 11:** monitoring began at 09:42 and YouTube was
  detected and enforced at 12:09 after more than two hours. Recorded
  heartbeats reported `accessibility_service_active=true`.

Doze delayed heartbeat delivery on both devices. That is expected platform
behavior. It was not considered a functional failure because Accessibility
blocking worked when the user opened YouTube after the idle period.

## 5. Observed Platform Behavior And Product Requirements

### Accessibility state and Force stop

- Android does not allow an app to silently re-enable its own Accessibility
  Service after the user force stops it.
- After Force stop, the product must show blocking as unavailable until the
  user manually enables the service again and starts/resumes protection.
- On the observed devices, after the user enables the service again, wait at
  least 10 seconds before relying on the dashboard status. The product should
  wait for a service-connected/active signal, not assume the Settings toggle
  took effect instantly.

### Battery settings are not uniform

- On vivo V2509, the OEM setting **Allow background usage** was enabled, but
  Android's standard `isIgnoringBatteryOptimizations()` check remained `false`.
- This is not a false default value. The Vivo OEM setting and the standard
  Android battery-optimization exemption are different controls.
- The final product must present OEM-specific guidance separately from the
  standard Android battery-exemption status. It must not say background
  protection is unavailable solely because Vivo reports the standard exemption
  as false when the relevant OEM setting is enabled.

### User-visible limitation

Accessibility blocking cannot provide enterprise-grade package suspension. A
blocked app may render briefly before the Accessibility callback sends the
user Home, and rapid repeated launches cannot be promised a mathematically
zero bypass rate. Product copy must describe this as user-authorized focus
support, never as impossible-to-bypass device control.

## 6. Product Implementation Requirements

The real product should keep platform code behind the existing
`BlockingController` and `NotificationController` interfaces, with an
`AccessibilityBlockingController` implementation.

Required product behavior:

1. Ask for permissions only when the user starts a feature that needs them.
2. Before opening Android Accessibility settings, show a standalone,
   prominent in-app disclosure explaining which app-window information the
   service observes, why it is needed, and that it returns the user Home for
   selected blocked apps. Require affirmative consent.
3. Store and expose a truthful health state: `ACTIVE`, `DEGRADED`, or
   `UNAVAILABLE`.
4. Re-check Accessibility state when the app resumes and while an active
   session is monitored. Show a repair action when it is unavailable.
5. Persist active-session state and selected packages immediately, then use a
   boot receiver and recovery flow after reboot.
6. Keep a visible foreground notification while an active session is being
   monitored, subject to the Android notification-permission rules for the
   chosen target SDK.
7. Provide manufacturer-aware onboarding, but keep it advisory. Record the
   exact manufacturer, model, Android version, and health state for support
   diagnostics.
8. Preserve a local, exportable diagnostic log for support and regression
   investigations. Do not transmit app-window or notification data by default.

## 7. Google Play And Privacy Gate

Accessibility Service is a sensitive API. Before a Play-distributed build, the
product needs all of the following:

- An accurate Accessibility API declaration in Play Console.
- A prominent in-app disclosure and affirmative consent before the Settings
  flow. It must be separate from a general privacy policy.
- An accurate Data safety form, privacy policy, and Play listing explanation
  for the narrowly scoped focus-blocking use.
- A review video showing the disclosure, consent, permission grant, refusal
  path, and the core blocking feature.

The product must not declare itself an accessibility tool unless its primary
purpose genuinely serves users with disabilities. Review the current official
policy before submission:
https://support.google.com/googleplay/android-developer/answer/10964491

## 8. Remaining Validation And Update Rules

Before declaring broad market readiness, update this document with:

1. Manufacturer Setting Drift results after 24-48 hours for each available
   device.
2. POCO/Xiaomi-ecosystem test results, including exact model, Android/HyperOS
   version, onboarding settings, and exported-log evidence.
3. Any device-specific onboarding instructions that have been shown to be
   necessary and stable.

Do not update `architecture.md` or `feasibility_spike_spec.md` merely because
an alternative was proposed. Update them only when this evidence record shows
the alternative has been tested and accepted.

## 9. Final Scope Decision At This Point

The feasibility spike supports proceeding with the Deep Work product using
user-authorized Accessibility-based redirection for selected distracting apps,
plus DND notification-interruption protection and truthful health reporting.

It does not support promising absolute app lockout, silent recovery after
Force stop, or universal OEM behavior without continued monitoring and
device-specific user guidance.
