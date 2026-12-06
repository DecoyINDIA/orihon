# Device acceptance workbook

Status: **physical-device results pending**. Use the matrix to record observed
OEM wallpaper behaviour, battery use and accessibility.

## First pass on a phone

1. Install the debug APK (`com.orihon.app.debug`) with
   `adb install -r app/build/outputs/apk/debug/app-debug.apk`. Use a device with
   no prior installation for first-run and reminder opt-in checks.
2. Complete or skip setup. Check that Today, Year Book and Settings open and
   that the clock preview and layout chooser are on the Settings tab. In
   prelaunch builds, Today and Year Book show the waiting state.
3. With approved scheduled artwork available, open **Set as wallpaper**,
   cancel once, then apply **Live wallpaper** to Home. Verify the clock
   advances. Open **Settings → Change wallpaper**, cancel, and verify the
   existing live wallpaper. Apply **Lock screen · paper only** and confirm the
   lock screen shows only the system clock.
4. In airplane mode, change the clock layout, share a card and reopen Orihon
   after reboot. Record the phone, operating system, launcher, app version
   and observed behavior.

[Artwork review evidence](ARTWORK_REVIEW.md) describes the retired review build.
Reference fixtures are available to instrumentation for local verification.

## Automated Android coverage

Before the split, the detached checkout passed all 16 instrumentation tests on
an API 36 emulator. The independent host sweep passed 1,051,200 default Inline
clock checks across both variants of 365 Edition candidates.
[Independent verification](evidence/cutout-independent-verification.md)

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

| Device family | Versions | Home live depth | Lock paper-only | Reboot/timezone | Offline | Battery | Evidence |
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

1. Fresh install: verify **Get started**, **Continue** and **Skip setup** from
   the welcome and optional steps. Relaunch and check Today opens immediately.
   Use a fresh install in a recognized time zone in each hemisphere to verify
   the initial selection and pinned dates.
2. Set a home live wallpaper through the system picker. Cancel the picker once;
   returning to Orihon must not falsely claim that wallpaper was applied.
3. Set lock paper-only. Check with always-on display, screen-off/on, a secure
   keyguard and unlock transitions. No Orihon clock should compete with the
   system lock clock in default flows. Lock-depth capability remains unverified
   and is not offered as a proven OEM feature.
4. Check that opening a wallpaper preview does not consume a Shuffle draw.
5. With the wallpaper visible, cross local midnight and verify the
   correct hemisphere page appears within one minute. With the screen hidden,
   verify the correct page appears on next visibility; the implementation pauses
   rendering while hidden. Record any OEM delay rather than marking a pass.
6. Change timezone across midnight, test DST gap/overlap, reboot, update the app,
   rotate the device and check the light paper stays readable when the phone
   changes system theme. A missing future asset must
   preserve the last downloaded page and explain the update requirement.
7. Test Shuffle through a full cycle and a calendar-year rollover with persisted
   state. Include mode changes and a backwards clock change.
   Previously lived folds must not repeat within the same cycle.

## Legibility, accessibility and speed

- Render every shipped light fold at all 1,440 minute values
  with Inline, the default layout, and the bundled fonts. Check alpha coverage
  per digit, viewport fit and the nudge/reduce/front fallback.
  Repeat this check with the actual approved production pack.
- On a fresh install and after **Reset clock settings**, check that the time is
  on one horizontal line. At 100% size, check that **09:11** and **23:59** fit
  with Auto depth. Select **Stacked**, restart the app and confirm
  that the selected layout persists.
- Test Inline, Stacked, date-only and no-clock layouts, all faces, 60–140% size,
  extreme positions and budget values. Include landscape and unusually narrow
  screens. Check long localized dates and numerals in the 12-hour layout.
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

## Offline use, reminders, Play distribution and sharing

Install all required content, then launch in airplane mode. Check Today,
live and static paper, clock controls, the Year Book, Shuffle and local
share generation. Try a missed content update.

Reminders start off. Test denial, opt-in, chosen time, Doze delay, disabling,
reboot, timezone and duplicate delivery. They may be inexact; there must never be
more than one notification for the same local date.

Run the future [paid-download acceptance checks](PLAY_PAID_DOWNLOAD.md) on the
actual Google Play storefront. Record purchase, same-account reinstall, refund
and regional buyer price separately from offline device testing.

Generate all three share cards. Read their URIs in another receiving app, inspect
1080×1350 output, long text, the absence of a clock, real history
counts, missing artwork and future placeholders and a week spanning 1 January. Debug references
must remain visibly labelled and must not carry a real-product download link.

## Release evidence

Attach the filled matrix, raw measurements, screenshots, instrumented-test XML,
content report, Play storefront results and exact signed artifact hash to the release.
If any gate is pending, record its owner and next action. Do not replace missing
measurements with a subjective score or a claim that an emulator proves every OEM.
## Gallery Plate follow-through

Use the [exact Gallery Plate review APK](VERIFICATION.md#4-december-2026-gallery-plate-review-apk).
Start with Common Raven on Home and a separate Lock image to reproduce the
surface split from the [clock investigation](evidence/clock-lifecycle.md).
Lock and unlock repeatedly. Score a frame after the launcher visibly regains
focus, and record whether the time is present before the next minute. Repeat
with shared live Home and Lock surfaces where available. Include a restart,
return from Settings and a local midnight change on the stock calendar build.

On the same phone, compare Preview and applied Home with the same fold,
clock and framing. Change vertical position and zoom separately and together,
relaunch, then reset. At 200% text confirm both pinned Today actions are
readable and the pinned Clock preview remains visible while controls scroll.
