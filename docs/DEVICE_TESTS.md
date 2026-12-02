# Device acceptance workbook

Status: **not executed on the real-device matrix**. A passing unit test or a
composition render is not evidence for OEM wallpaper behaviour, battery use,
Play payments or full accessibility. Fill a row only after observing it.

## Automated Android coverage

The API 36 AOSP Automated Test Device runs the repository, sharing and Compose
instrumentation tests. Exact final results and artifact hashes are recorded in
[Verification](VERIFICATION.md). This checks real Android application behavior,
including local persistence and asset access; it does not fill the physical-device
matrix below. The ATD image disables hardware rendering and omits SystemUI and
the wallpaper picker, so its black screen captures are not app screenshots.
The UI images recorded separately come from the actual Compose screens rendered
with Layoutlib. Neither source is presented as a Play listing screenshot.
These ATD limitations are documented in the
[Android Developers ATD guide](https://developer.android.com/studio/test/managed-devices#atd).

## Matrix

| Device family | Versions | Home live depth | Lock paper-only | Reboot/timezone | Billing/offline | Battery | Evidence |
| --- | --- | --- | --- | --- | --- | --- | --- |
| Pixel, stock Android | Android 12 through current | Pending | Pending | Pending | Pending | Pending | None |
| Samsung, One UI | Oldest supported + current | Pending | Pending | Pending | Pending | Pending | None |
| OnePlus / OPPO | Oldest supported + current | Pending | Pending | Pending | Pending | Pending | None |
| vivo | Oldest supported + current | Pending | Pending | Pending | Pending | Pending | None |
| Xiaomi | Oldest supported + current | Pending | Pending | Pending | Pending | Pending | None |

For each run record model, OS/build number, launcher, screen dimensions/density,
display zoom/font size, battery mode, app version and commit, tested content pack,
date/timezone, steps, result and a screenshot or log. Redact purchase tokens and
personal information from evidence before sharing it.

## Wallpaper and local date

1. Fresh install: complete or skip the three onboarding screens. No paywall should
   interrupt onboarding. Choose each hemisphere and verify its pinned dates.
2. Set a home live wallpaper through the system picker. Cancel the picker once;
   returning to Orihon must not falsely claim that wallpaper was applied.
3. Set lock paper-only. Check with always-on display, screen-off/on, a secure
   keyguard and unlock transitions. No Orihon clock should compete with the
   system lock clock in default flows. Lock-depth capability remains unverified
   and is not offered as a proven OEM feature.
4. Free tier: let the local date advance. The selected wallpaper stays until an
   explicit page turn. Opening a preview must not silently advance it.
5. Paid tier: with the wallpaper visible, cross local midnight and verify the
   correct hemisphere page appears within one minute. With the screen hidden,
   verify the correct page appears on next visibility; the implementation pauses
   rendering while hidden. Record any OEM delay rather than marking a pass.
6. Change timezone across midnight, test DST gap/overlap, reboot, update the app,
   rotate the device and change system light/dark. A missing future asset must
   preserve the last downloaded page and explain the update requirement.
7. Test Shuffle through a full cycle and a calendar-year rollover with persisted
   state; include mode changes, hemisphere changes and a backwards clock change.
   Previously lived folds must not repeat within the same cycle.

## Legibility, accessibility and speed

- Render every shipped fold at all 1,440 minute values with the real fonts. Check
  alpha coverage per digit, viewport fit and the nudge/reduce/front fallback.
  Three reference artworks do not satisfy the complete production-content gate.
- Test stacked, inline, date-only and no-clock layouts, all faces, 60–140% size,
  extreme positions and budget values. Include landscape and unusually narrow
  screens. Long localized dates and 12-hour period labels must fit.
- Enable TalkBack, 200% font size, large display size, dark mode, RTL pseudo-locale
  and reduced motion. Read labels in order; verify that controls remain reachable
  and that one action has one meaningful accessibility announcement.
- Measure cold start on an identified mid-range device. The brief's target is
  ≤1.5 seconds and smooth 60 fps interaction; no measurement is claimed here.

## Battery experiment

Use the same device, OS, brightness, radios, apps, wallpaper settings and a
repeatable 24-hour screen-on/off schedule. Compare against a static wallpaper
over repeated alternating runs. Record charge behaviour, thermal state, screen
time and attribution with the measurement method. Distinguish noise from a
repeatable difference. Verify no draw loop, sensor, wake lock or hidden rendering.
Do not publish "same as static" or "zero battery" based on an implementation
inspection alone. The required measured acceptance result is still pending.

## Offline, reminders, purchases and shares

Install all required content, then use airplane mode. Today, live/static paper,
clock controls for cached verified owners, Year Book and local share generation
must work. Try a missed update. A failed purchase query must preserve saved rights.

Reminders start off. Test denial, opt-in, chosen time, Doze delay, disabling,
reboot, timezone and duplicate delivery. They may be inexact; there must never be
more than one notification for the same local date.

Use Play licence testers for purchase, pending payment, cancellation, restore,
acknowledgement, refund and switching Play accounts. Test 30 September versus
1 October under the documented transaction-date basis and older-owned-Edition
rollover. See Google's [billing test guide](https://developer.android.com/google/play/billing/test).

Generate all three share cards. Read their URIs in another receiving app, inspect
1080×1350 output, long text, both themes, the absence of a clock, real history
counts, missed/free placeholders and a week spanning 1 January. Debug references
must remain visibly labelled and must not carry a real-product download link.

## Release evidence

Attach the filled matrix, raw measurements, screenshots, instrumented-test XML,
content report, billing results and exact signed artifact hash to the release.
If any gate is pending, record its owner and next action. Do not replace missing
measurements with a subjective score or a claim that an emulator proves every OEM.
