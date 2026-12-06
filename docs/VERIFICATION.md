# Verification and delivery

Production release remains blocked by the
[content, review and external acceptance requirements](RELEASE_GATES.md).

## 6 December 2026 install-day artwork APK

- The private APK is `build/install-day/orihon-install-day-artwork-review.apk`.
  Its SHA-256 is
  `e8258df88c960aaf479c195689a1f48b6957256c5f4530e45ba4a8992a53837f`.
  APK Signature Scheme v2 verification passed. A ZIP comparison verified each
  of the 366 light subjects, 366 paper plates and 366 metadata files against
  the audited candidate pack, including the replacement Leap Fold. The previous
  Settings preview APK held three reference subjects and zero plates.
- The standard debug build passed 59 core JVM tests, 24 app JVM tests, Android
  lint and 23 Android 16 instrumentation tests. The focused regressions cover a
  midyear opening, omission of preinstall dates, persistence of opened history
  and current-day artwork in the Year Book. All 31 content tooling tests and
  eight localization tooling tests passed. Release content preflight still
  rejected the unapproved pack.
- On an Android 16 emulator with airplane mode on and Wi-Fi off, a fresh
  install of the exact review APK on simulated 15 July 2026 showed Edelweiss
  (No. 197) in Today, Settings and the first Year Book tile. The book showed one
  opened page and began on July 15. Android's picker applied the live wallpaper
  to Home. Changing the emulator date to July 16 while Home was visible changed
  the wallpaper to Green Shield Bug (No. 198). On returning to Orihon, Today and
  the book agreed and the book showed two opened pages. Captures and test logs
  are under `build/install-day`. Physical-device acceptance remains open.

## 6 December 2026 Settings preview and Lilac Mist

- The debug APK is `build/settings-preview/orihon-settings-preview.apk`.
  Its SHA-256 is `1855e3bff221e5f6631d06c6aa636c30cb9c29c8c5b312742f13f0fae2e88136`.
  Android APK Signature Scheme v2 verification passed.
- Two focused Android 16 instrumentation tests passed on that APK. The Settings
  test starts before launch with **Sample artwork**, checks that framing controls
  are available, advances to an eligible fixture-backed fold, and checks that the
  sample label returns when the next fold is unavailable. The app smoke test covers
  clock layout persistence and Settings navigation.
- Android 16 emulator captures show the sailboat overlapping the clock in
  [stacked](evidence/settings-preview/settings.png) and
  [single-line](evidence/settings-preview/inline.png) layouts. The
  [layout picker](evidence/settings-preview/layout-choices.png) and
  [advanced controls](evidence/settings-preview/advanced.png) show selected
  states, navigation facets, switches and slider tracks in Lilac Mist.
  Settings was also checked at 200% font size in
  [portrait](evidence/settings-preview/large-text.png) and
  [landscape](evidence/settings-preview/landscape.png). The sample is a Settings
  illustration with no Edition or Prelude entry.
- Debug assembly, Android lint, 59 core JVM tests, 24 app JVM tests and eight
  localization tooling tests passed. The **Sample artwork** label awaits translation
  into the seven additional launch languages.

## 6 December 2026 production interface

- JDK 17 built the debug and instrumentation APKs. Android lint, 59 core JVM
  tests, 24 app JVM tests, 31 content tests and eight localization tests passed.
- The debug APK SHA-256 was
  `f09c6280232a520468e1f2a7ff24505d05afc2905a45e35ddb7d8a1449e3c968`.
  The normal app follows the calendar and shows the waiting state before the
  first daily fold. Instrumentation explicitly opts into its reference assets.
- All 21 instrumentation tests passed on Android 16 using the same source with
  an isolated application ID to preserve existing test installs. The main run
  recorded 19 passes before an emulator timeout. The focused run passed both
  remaining tests for large-text welcome and daily Year Book artwork.
- Inspected Today and combined Settings on the emulator. The combined screen
  also rendered at 375 dp portrait and 760 dp landscape with 200% font size and
  system animations disabled. The captures use the real prelaunch calendar and
  are retained locally under `build/product-ui`.
- A production bundle attempt stopped at the content and localization gates.
  The candidate and reference assets supply no production evidence.

## 6 December 2026 clock and paper texture follow-up

An isolated Android 16 emulator showed the corrected Rice Paper texture, the
restored ink clock and the crane composition. Today, Year Book, Clock and
Settings opened; switching the clock layout changed its preview. The Android
wallpaper picker applied the live wallpaper to Home, where the crane and clock
were visible. The app build and JVM checks passed, including a regression for
the original ink and vermilion clock colours. An earlier texture implementation
crashed on Android and was corrected before these captures. The UI text and
artwork remain low contrast, and physical-device acceptance is still open.
[Emulator details and captures](PALETTE_REVIEW.md#6-december-emulator-follow-up).

## 6 December 2026 palette and logo review

At commit `0bb4777`, the stock debug APK assembled with JDK 17; 23 app and
59 core JVM tests passed. The first attempt using JDK 21 failed on mismatched
Java and Kotlin targets. The supplied-logo store feature graphic was inspected
locally. An emulator installation succeeded, but its Android system process
became unresponsive before an app-screen review could be completed. No new
physical-device result or instrumentation pass is claimed. Exact scope,
artifact checksum and the unresolved 1.39:1 contrast are recorded in the
[palette review](PALETTE_REVIEW.md#verification-and-limits).

## 5 December 2026 current wallpaper and Settings APK

`build/device-testing/orihon-0.1.0-artwork-review-5.apk` is `com.orihon.app.debug`
(`0.1.0-artwork-review-5`, 322,716,141 bytes). Android APK Signature Scheme v2
verification passed. SHA-256 is
`e2137c2a7ef4eced091e422a4ff012faf44ca0dcbabb05276a674157bda7af85`.
All 1,098 packaged fold files matched staging.

- Artwork review displays one fitted preview of the selected wallpaper in Year
  Book. It leaves the actual calendar closed until the real schedule begins.
- Settings removes Hemisphere, North and South. The existing time-zone default
  and saved almanac selection still determine the calendar.
- The review APK and regression tests assembled successfully. The OnePlus
  disconnected before the update, and the review APK was delivered as a file.
- The standard reference build passed 59 core and 23 app JVM tests. Android
  lint reported zero errors and 72 warnings. All eight locale tooling tests passed.

## 5 December 2026 Year Book review APK

The local `build/device-testing/orihon-0.1.0-artwork-review-4.apk` is
`com.orihon.app.debug` (`0.1.0-artwork-review-4`, 322,716,141 bytes).
APK Signature Scheme v2 passed and the installed OnePlus `base.apk` matched
SHA-256 `bd43655003477931c1ed879b1861f20f87c34f8d11d50e1aeab46942b69ea914`.
All 1,098 subject, plate, and metadata files matched the staged review pack.

- On the reporting OnePlus CPH2649, the previous APK showed earlier June
  subjects under Edition 2028 with zero opened pages. Tapping a card opened
  the larger fold sheet and its wallpaper action.
- The in-place update preserved the exact saved preferences and the Orihon
  wallpaper assignment. Today displayed **Artwork review** and the Year Book
  displayed **Your Year Book opens with the first daily fold.** The local check
  is captured in `build/device-testing/oneplus-year-book-review-4.png`.
- The standard reference build passed 59 core and 23 app JVM tests. Android
  lint reported zero errors and 71 warnings. The full review app and companion
  instrumentation APK both assembled successfully. Locale validation and
  all eight locale tooling tests passed. The two new strings await translation.
- The Android 16 emulator failed to start the targeted instrumentation process.
  The same Year Book test passed in 1.531 seconds on the OnePlus using an
  isolated reference package. It checked review mode, the real prelaunch
  state, the first active day, and the transition to the following day. The
  previous day's artwork and tile action were absent after the date advanced.
  The isolated app and test packages were removed after the run.

## 4 December 2026 Gallery Plate review APK

The private installable `build/device-testing/orihon-0.1.0-gallery-review.apk`
is `com.orihon.app.debug` (`0.1.0-artwork-review-3`, 323,288,867 bytes).
It was built from source commit
[`5f14a076cabf387c0ef595e54b4c07b4a54b4ea6`](https://github.com/DecoyINDIA/orihon/commit/5f14a076cabf387c0ef595e54b4c07b4a54b4ea6).
The APK SHA-256 is
`bc68649993726958765745bbc0c6935b6edbdf6261795bd49a18f69f4cedbc84`.
Android APK Signature Scheme v2 passed verification. The Android 16 emulator's
installed `base.apk` returned the same hash.

- All 1,098 packaged review inputs matched staging. The 365 carried-over folds
  retained their exact subjects, plates and metadata. No. 060 now has its own
  [frog candidate and paper plate](ARTWORK_REVIEW.md). These are review assets.
- 57 core and 21 app JVM tests passed. Native Skia checked all 1,440 minutes on
  seven light folds, including Cyclamen, Magnificent Frigatebird, Common
  Swallowtail, Red-eyed Tree Frog, Common Raven and English Lavender. The
  10,080 renders passed viewport fit and occlusion checks. The checked
  asset and renderer hashes are recorded in the
  [sample report](evidence/gallery-candidate-clock.json).
- The [design board and three 320 × 640 concepts](redesign/README.md) document
  how Gallery Plate was chosen. The [clock lifecycle investigation](evidence/clock-lifecycle.md)
  records the reproduced failure and the isolated comparison build.
- Small-screen review used an Android 16 emulator at 320 × 640 dp. The
  [before capture](redesign/baseline-today.png) and
  [Gallery Plate capture](redesign/gallery-review/today-crane.png) use the same
  crane. Preview and Apply stay available when the Today caption scrolls.
- On the installed APK, the Android picker accepted a Home live installation
  after a separate cancellation attempt left the previous wallpaper in place.
  Android reported Orihon as the Home engine and a separate static Lock image.
  Vertical and zoom inputs produced separate saved values and refreshed the
  pinned preview. The preceding integrated build also exercised relaunch and
  reset in the UI. The host renderer regression checked exact reset, clock
  geometry and a stationary paper pixel at a controlled clock time.
- The preceding integrated build ran at 200% text and kept the Clock preview
  pinned while the controls scrolled. That inspection found a wrapped Preview
  label on Today. The delivered source widens the action and uses one line.
  The earlier capture does not establish final 200% acceptance.
- The companion instrumentation APK built and installed. Android's activity
  and UI automation commands stopped responding during the final-device run.
  After reboot, Android logged that the instrumentation process failed to
  complete startup and killed it before reporting the two targeted tests.
  There is no completed instrumentation report for the delivered build.

The debug APK uses review navigation. The stock development target is still
available for calendar and state tests. The production content review, a
production-mask clock sweep, physical phones, startup benchmarks and battery
measurements remain open. Some emulator cold captures needed a longer wait for
the first artwork frame. The local review APK is debug-signed.

## 4 December 2026 phone fixes review APK

The private full Edition APK is `build/device-testing/orihon-0.1.0-artwork-review-2.apk`
(`com.orihon.app.debug`, 322,152,028 bytes). Source commit
[`b30df30`](https://github.com/DecoyINDIA/orihon/commit/b30df30f0b233ac606e1a434cbcd741b92ca1595).

- SHA-256 `507836f668b778a5dff8e90d82ae9db130e5c46ff47cc88e6c1624157f6632fa`.
- Android APK Signature Scheme v2 verified. The emulator's installed `base.apk`
  returned the same SHA-256. The 366 subjects, 365 plates and 366 fold metadata
  files match the previous full Edition review APK byte for byte.
- The standard reference configuration passed all 57 core and 18 app JVM tests.
  The three-fold reference sweep requires the stock reference assets. The
  bundled full Edition APK was tested separately on Android.

**Android 16 emulator, 320 × 640 dp portrait**

| Fix | Result on the installed APK |
|---|---|
| Folded paper | Pass. Inspected Welcome, Today, Year Book, Clock and Settings for the shared folded icons, paper grain, creases and shadows. The full Edition subjects and plates passed the byte comparison above. |
| Hemisphere | Pass. Fresh Sydney setup went straight from Welcome to wallpaper setup and saved South. Fresh UTC setup used North. Settings changed the almanac to North, which persisted after changing the zone to Auckland and relaunching. An in-place update with a prior-version settings fixture preserved South and completed onboarding. The APK declares no location permission. |
| Clock fonts | Pass. IBM Plex Mono and Barlow Condensed rendered in the pinned preview and on the applied Home live wallpaper with no active network. The in-place update preserved Fraunces Italic from the prior-version fixture. |
| Pinned preview | Pass at 100% and 200% system text size. Scrolled the controls to the bottom and changed Numeral colour to Vermilion. The preview kept its bounds and showed the change in the first captured frame, within half a second at both settings. Reset also updated the visible preview from the bottom of the panel. |

Local screenshots for these checks are under `build/device-testing/phone-fixes/`.

The two bundled font files contain distinct, nonempty glyphs for Latin digits
0–9 and the colon. The [font source manifest](../app/src/main/res/raw/font_sources.txt)
records the upstream SIL OFL 1.1 files and hashes. The new faces rely on Android's
existing font fallback for localized non-Latin digits. Those combinations await
visual verification.

**Physical phone — unverified for all four fixes.** No physical Android device
was connected. The artwork remains review material pending documented approval.

## 4 December 2026 full Edition review APK

`build/device-testing/orihon-366-folds-review.apk` is a debug update for
`com.orihon.app.debug` (322,273,547 bytes). Its SHA-256 is
`104371830beecc62b2418a53355d79190f0b6f0358a112cc462f5050512eab96`.
Android's v2 APK signature verified. All 366 light subject hashes and the
365 study plate hashes match the packaged candidate metadata. The existing
procedural Red-eyed Tree Frog (No. 060) uses the default paper backdrop.

The APK installed over the preceding artwork review build on an API 36
emulator. Two targeted instrumentation tests passed. They cover switching all
four tabs, selection after Activity recreation, and artwork-review cycling
through No. 060, persistence and wraparound. The tab labels and icons were
visually checked at 100% and 200% system font size on a 320 dp-wide emulator.
Physical-device acceptance and production artwork approval remain open.

## 4 December 2026 artwork review APK

`build/device-testing/orihon-artwork-review.apk` is a debug update for
`com.orihon.app.debug` (`0.1.0-artwork-review`, 321,685,194 bytes).
SHA-256 is `644d16e4c3bf85283c0d0f311e36a7649cd478d38e3d959bb41f4d9853d82f31`.
The Android debug signature passed verification. The 365 packaged subjects and
365 plates matched their light candidate metadata, and each metadata record
matched the SHA-256 of the corresponding original artwork.

The API 36 Pixel launcher emulator accepted an in-place update with Orihon
already set as the live wallpaper. **Next wallpaper** advanced No. 001 to
No. 002. A double-tap on empty Home space advanced No. 002 to No. 003 and
changed the rendered subject. The targeted instrumentation test passed and
verified catalogue gaps, wraparound, persistence, and isolation from lived
history. Physical launcher acceptance and art approval remain open.

## 4 December 2026 reference phone-testing preview

The light-only Orihon `0.1.0-preview` APK (`com.orihon.app.debug`) from
`066e48d` is in `app/build/outputs/apk/debug/app-debug.apk` (14,455,233 bytes).
Its SHA-256 is `3bee3164c758c476052d2161e4a974c8dc8902c7f35c93af267e3fb3f73df67f`.
It matches the installed APK checked on the Android 16 emulator and the
light APK recorded in the split verification. The debug signature was verified.

- Gradle verification passed with JDK 17. The reports contain 57 core tests,
  18 app JVM tests, 4,320 light reference clock checks and zero lint errors
  (46 warnings).
- Content and localization validation passed with 31 and 8 Python tests,
  respectively. Localization validation passed on Windows with Python
  UTF-8 mode disabled.
- On the exact APK, the welcome sheet opened, **Skip setup** reached Today,
  and the system picker applied the live wallpaper to Home. Android reported
  the Orihon service active on Home and its separate static lock wallpaper.
- All 16 Android instrumentation tests passed in 66.941 seconds on API 36.
  The instrumentation target used the same sources with an isolated package
  ID to protect the existing preview's saved data.
- The three production preflights rejected the incomplete approved content,
  clock coverage and reviewed locale packaging.

Use the [phone smoke checklist](DEVICE_TESTS.md#first-pass-on-a-phone) to start
physical-device testing. The matrix and battery measurements remain pending.

## Paid-download preview

Checked **2 December 2026** on the debug reference build from
[`348a30a`](https://github.com/DecoyINDIA/orihon/commit/348a30a).
The app APK SHA-256 is
`dc9d37ad6bc8cd5699531510269b3bd40e0fe14ed310443d2468261af4115b9f`.
The instrumentation APK SHA-256 is
`8ecc611c86c9c4057c6ee6636151c945c693de6dc1abb9d73e68f3f879aef12c`.

| Check | Observed result |
| --- | --- |
| Build and lint | The debug APK and instrumentation APK assembled with JDK 17. Lint reported 0 errors and 44 warnings. |
| Automated tests | 56 core JVM, 12 app JVM, 21 content Python and 8 localization Python tests passed. The renderer passed 8,640 frames across the three reference subjects and two themes. |
| Android instrumentation | 15 passed on a fresh API 36 Google APIs emulator in airplane mode with Wi-Fi disabled. Coverage includes the welcome, Get started, Continue, ending optional setup, activity recreation, large-text skip, local preferences, sharing, date-based wallpaper selection and Shuffle. |
| Offline process relaunch | A fresh launch showed the welcome. Skip setup opened Today. A force-stop and cold relaunch with radios still disabled opened Today directly. |
| System wallpaper selection and rotation | Selected Home screen in Android's live wallpaper picker. With the launcher visible and the emulator offline, moving its local date from 1 January to 4 February 2028 changed the active fold from Crane to Morpho. Advancing to 5 February retained Morpho because that date's art was absent. |
| Checkout audit | The APK manifest declares neither the Play Billing permission nor internet access. The DEX and app source audits found no Billing Client, in-app checkout or restore flow. |

These results cover a locally installed reference APK. A signed production AAB,
physical-device acceptance, buyer checkout, Play-delivered install and updates,
same-account reinstall, refunds and live regional price previews remain release
work. [Paid-download verification checklist](PLAY_PAID_DOWNLOAD.md)

## Original engineering preview archive

The sections below record the earlier debug build and its verification.

### Delivered build

| Item | Value |
|---|---|
| Application | `com.orihon.app.debug` |
| Version | `0.1.0-preview` · version code 1 |
| Variant | Debug, reference composition studies, purchases disabled |
| Supported API declaration | Minimum 26, target 36, compile platform 37.1 |
| Source commit | `02e43384d6ff7c6f08489e4f97bdd9b8e451f4ad` |
| APK | `app/build/outputs/apk/debug/app-debug.apk` |
| APK bytes | 16,175,413 |
| APK SHA-256 | `52686a760329507fc1ebaa3d79a153796f1ee10e4ed687340f5ea23c24ee57fd` |
| Test APK SHA-256 | `21530efec1ef2fa93f070f712990fbf905a9a985e7ff00405f8299a2dcfb7a92` |

The source commit contains the final code, resources and packaged content; later
documentation commits do not change this APK. This is a debug-signed install for
review. Publisher signing, Play distribution and a production AAB are separate
release work. The manifest's supported API range is not a claim that every version
or manufacturer has been tested.

### Observed checks

| Check | Result | Scope |
|---|---|---|
| Core JVM tests | **63 passed**, zero failures/errors/skips | Calendar, leap dates, hemispheres, Prelude, ownership boundaries, page turns, schedules, persisted Shuffle and history |
| App JVM tests | **21 passed**, zero failures/errors/skips | Six signed-receipt tests, six catalogue-localization tests, three strict asset-parser tests, three day-eight prompt tests and three native renderer tests |
| Content Python tests | **21 passed** | Canonical identity, content validation, provenance/approval rules, required calendar window and identity references |
| Localization Python tests | **8 passed** | Source/review parity, malformed review and catalogue values, placeholders and actual packaged locale checks |
| Native reference-clock sweep | **8,640 frames passed** | Three reference masks × light/dark × every minute of a 24-hour day |
| Android instrumentation | **15 passed**, zero failed/skipped statuses | Exact final APK on API 36 ATD; 182.885 seconds |
| Android lint | **0 errors, 51 warnings** | Debug variant; warning categories are recorded in the evidence |
| APK assembly | **Passed** | App and instrumentation APKs from the final source |

The suites total **128 passing tests**. The 8,640 frames are iterations inside one renderer test, not 8,640 additional
independent tests. Lint warnings include KTX suggestions, unused resources,
plural candidates, configuration reads and intentional synchronous preference
commits used to protect local state transitions. A clean error count is not a
claim of zero warnings or complete device acceptance.

The machine-readable result, suite totals, hashes and environment details are in
[verification.json](evidence/verification.json). The [final Android runner output](evidence/android-instrumentation.txt)
contains 15 starts, 15 successful statuses and `OK (15 tests)`. An earlier
14-test pass used an older APK and is not counted as a final-binary pass.

## Clock evidence

[reference-clock.json](evidence/reference-clock.json) records the masks, renderer,
clock rules and font hashes used by the proof. It runs the actual Android Canvas
renderer through Robolectric's native Android/Skia graphics at 1080 × 2400, API 35,
English and 24-hour time. The sweep checks viewport fit and the maximum permitted
alpha coverage of each clock glyph. It also requires genuine subject/clock
overlap for each reference composition, so a wholly front-layer clock cannot
masquerade as successful depth rendering. Separate tests exercise landscape and
the paper-only lock composition.

This proof covers **Crane 001, Morpho 035 and Lotus 189**, with the default sweep
configuration. It does not establish every setting combination, 12-hour period
label, locale, physical display or unproduced artwork. Production requires its
own complete sweep against all packaged Edition and Prelude masks. The verifier
rejects a reference-scope report as production evidence.

## Screen inspection and typography

The four [screen renders](SCREENSHOTS.md) use the actual Compose Today, Year Book,
Clock and Settings functions in Layoutlib. Both implementation review and root
review inspected the final PNGs. These are individual screen-content viewports,
without the activity navigation shell or system UI; they are not phone captures.

Inspection identified two concrete defects and the final build corrects both:

- The variable Fraunces font selected its heavy default for UI headings. Pinned
  static Light, Soft, Light Italic and Instrument Medium instances now preserve
  the intended weights on API 26 and in the preview renderer. The generator,
  source hashes, axes and OFL licenses are retained in the repository and app.
- Unspecified Material 3 roles introduced lavender outlines and switches. All
  theme roles now use the paper/ink palette, with transparent surface tint.

The four static font payloads inside the delivered APK were compared byte for
byte with their committed source files. The native clock sweep was regenerated
after the font correction. Manual image inspection does not approve final art or
replace full accessibility testing.

## Android runtime environment

The final instrumentation run passed on an API 36 AOSP Automated Test Device (ATD),
running with software acceleration on this host. The 15 tests cover
eight repository transactions, five share-card cases, navigation/theme persistence
and an always-reachable paywall dismissal at 200% font scale on a small viewport.

An earlier attempt was killed by Android's startup watchdog before JUnit discovery.
The [preserved ANR stack](evidence/runtime-startup-anr.txt) is in DEX extraction and
class loading, with approximately 6.18 seconds running and 23.27 seconds runnable
delay; the stock phone process was also timing out. No Orihon application frame or
Java exception was present in that startup trace. Both unchanged installed APKs
then completed standard ART `speed` precompilation, and the complete rerun passed.
Watchdogs and test assertions were retained. The emulator was stopped cleanly
after evidence capture. These events do not measure physical-phone startup speed.

ATD deliberately disables normal hardware rendering and removes SystemUI,
the wallpaper picker and other components. Its black screen captures therefore
cannot be used as app screenshots. These limitations are documented in the
[Android Developers ATD guide](https://developer.android.com/studio/test/managed-devices#atd).
The separate Layoutlib images and [actual Canvas share-card output](SCREENSHOTS.md#android-share-card-exports) provide bounded
visual evidence. No emulator result establishes Play Store transactions, OEM lock
behavior, the battery target, cold-start performance or the full device matrix.

## Production checks reject incomplete inputs

All three release preflight commands returned a nonzero exit status, as required
for the present incomplete production material:

| Gate | Observed rejection |
|---|---|
| Content | No approved production set; the January launch window requires 178 distinct Edition subjects across both hemisphere calendars, plus 31 separate Prelude pages |
| Clock | No current production-scope clock report; a passing reference sweep does not satisfy this gate |
| Localization | Seven 238-entry translation drafts have zero native approvals and are not packaged; English and production-catalogue review records are also incomplete |

See [preflight summary](evidence/release-preflight.json),
[content report](evidence/release-content.json),
[content output](evidence/release-content.txt),
[clock output](evidence/release-clock.txt) and
[localization output](evidence/release-localization.txt).
No approval flag, production score or real-world result was invented to turn
these checks green. Eleven English notes have sources; the full 366-entry Edition
still has 355 notes to complete and review. The ten Blender art candidates and
all three supplied reference compositions remain unapproved.

## Reproduce the checks

Use JDK 17 and the SDK versions declared in the build. The Gradle wrapper pins its
distribution. Content-tool requirements are in `tools/content/requirements.txt`.

```sh
python tools/content/validate_content.py
python -m unittest discover -s tools/content -p 'test_*.py'
python tools/i18n/validate.py
python -m unittest discover -s tools/i18n -p 'test_*.py'
./gradlew :core:test :app:testDebugUnitTest :app:lintDebug :app:assembleDebug :app:assembleDebugAndroidTest
./gradlew :app:connectedDebugAndroidTest
```

The last command requires a connected supported Android device/emulator. Runtime
instrumentation is separate from the hosted GitHub workflow. GitHub Actions runs
the Python checks, JVM suites, lint and debug assembly, and uploads the APK and
reports for successful runs. See the [workflow history](https://github.com/DecoyINDIA/orihon/actions/workflows/android.yml).

Hosted verification also **passed** for
[`7dd355d2206f03e28579aa9577505ae13372724e`](https://github.com/DecoyINDIA/orihon/actions/runs/46857274224),
which contains the same final application source plus documentation. Its result
was checked on 2 December 2026. Subsequent documentation commits have their own
workflow runs; this linked result remains the retained evidence for that revision.

To inspect intentional production rejection, run the commands wired into
`preReleaseBuild`:

```sh
python tools/content/validate_content.py --release --from-date 2028-01-01 --days 90 --report build/reports/content-release.json
python tools/platform/verify_clock_report.py
python tools/i18n/validate.py --release
```

## Review and remaining acceptance

Calendar/data/billing implementation and content/share/platform/UI work were
split across agents. Cross-review identified transaction, accessibility,
localization-boundary and validation defects that were corrected and tested.
That is engineering peer review within this work, not independent artist, native
language, counsel or customer approval. The original review scorecard is preserved
and has not been overwritten with a new invented score.

The [release gate ledger](RELEASE_GATES.md) and [device workbook](DEVICE_TESTS.md)
identify the evidence still required. The preview is ready for engineering and
design evaluation; the complete commercial release has not been approved.

## 3 December 2026 local release preflight

On JDK 17, Gradle configured the release task with no publisher key and rejects
a partially supplied signing configuration. No actual signing credential or
signed bundle was tested. `:app:bundleRelease` failed as designed at the content
gate with 178 required Edition subjects and missing metadata; it did not produce
an AAB. Existing core and app debug unit-test tasks passed from Gradle cache.
The content suite passed 23 tests and localization passed 8 tests with Python
UTF-8 mode enabled. The first localization run under Windows' default codepage
failed reading UTF-8 drafts; set `PYTHONUTF8=1` for these checks.

The subsequent uncached `:core:test :app:testDebugUnitTest --rerun-tasks`
completed successfully: 56 core and 12 app tests, with no failures. Separate
release checks rejected missing production clock proof and incomplete reviewed
locales. They do not establish physical-device or battery performance.

## Paired cutout and Inline clock verification

- The two host JVM suites, Android lint, debug APK and instrumentation APK
  assembly passed on JDK 17. The 31 Python content tests and eight localization
  tests passed. The content, clock and locale release checks each returned exit 1.
- The Android/Skia renderer verified 8,640 reference and 28,800 paired pilot
  Inline frames across both themes. The reference assets retain a separate
  Stacked depth regression. 09:11 and 23:59 fit at the default size in both
  variants. See the [reference proof](evidence/reference-clock.json) and
  [candidate pilot proof](evidence/paired-pilot-clock.json).
- All 16 instrumentation tests passed on the available API 36 emulator. The
  test build used a separate debug application ID because the installed preview
  had a different signing certificate. This preserved the existing installation
  and its data. Physical-device, battery and Play behavior remain unmeasured.
- Nine pilot folds passed candidate validation. No. 005 light reported 44.0%
  fill width against the 55% minimum. The twenty plates measured a minimum
  clock-zone contrast of 5.27:1. Two runs from the same local mattes produced
  identical hashes for all 50 output files. See the [first run](evidence/paired-pilot-run-log.json),
  [repeat](evidence/paired-pilot-repeat-log.json) and [visual triage](evidence/cutout-triage.md).

| Pilot payload | Files | Total bytes | Min / median / max bytes |
| --- | ---: | ---: | ---: |
| Transparent subjects | 20 | 17,335,580 | 473,308 / 913,607 / 1,182,296 |
| Reconstructed plates | 20 | 167,346 | 2,554 / 9,235 / 11,380 |
| Shared grain | 1 | 4,159 | 4,159 |

The subjects use lossless WebP and exceed the original 150 KB per-subject
budget. These are source payload measurements. The approved pack, compressed
download and on-device storage sizes remain unmeasured.

### Prelude candidate export

All 31 Northern December Edition folds passed candidate content validation and
89,280 native Inline frames. After an initial lack of overlap in the light
variants for 357 and 359, the shared anchors were adjusted and every minute
was rerun. The separately exported Prelude copies matched all 124 WebP
checksums. A test of the production check rejected the unapproved candidate.
See the [Edition clock proof](evidence/prelude-edition-clock.json)
and [Prelude manifest](evidence/prelude-cutout-candidates.json).

| Prelude payload | Files | Total bytes | Min / median / max bytes |
| --- | ---: | ---: | ---: |
| Transparent subjects | 62 | 54,727,242 | 427,916 / 898,733 / 1,456,068 |
| Reconstructed plates | 62 | 463,138 | 2,842 / 7,728 / 12,090 |

### Edition candidate batch

The local run generated all 365 available study pairs. Fold 060 is the only
missing study. DirectML ran out of memory on the host, and OpenVINO failed
during Intel Arc inference. Three resumable CPU ranges completed the batch
after the December range and pilot. Every staged WebP was checked against
its recorded SHA-256. See the [batch run](evidence/cutout-edition-run.json)
and [payload manifest](evidence/cutout-edition-manifest.json).

| Edition payload | Files | Total bytes | Min / median / max bytes |
| --- | ---: | ---: | ---: |
| Transparent subjects | 730 | 619,641,328 | 257,304 / 850,308 / 1,600,824 |
| Reconstructed plates | 730 | 5,266,238 | 1,502 / 7,390 / 14,444 |
| Shared grain | 1 | 4,159 | 4,159 |

The 177 available Edition pairs in the 90-day launch window account for
303,638,536 bytes of images. Adding the 31 Prelude pairs and shared grain
brings that subtotal to 358,833,075 bytes. Metadata, application code, pack
overhead and Play compression are outside this subtotal.

The engineering visual inspection covered both variants of all 365 folds,
including source comparison, all 730 native previews and 200% edge samples.
It recorded findings on 247 folds. The automated validator passed 322 folds and
flagged 43. It found 56 variant fill-width issues, four possible halos and three
plates below 4.5:1 clock-zone contrast (065 dark, 169 dark and 190 dark). The
[fold-by-fold visual triage](evidence/cutout-triage.md) records the observed
issues separately from the [automated findings](evidence/cutout-edition-validation.json).

The native candidate sweep passed all 1,051,200 checks, covering 1,440 minute
values for each variant of every Edition fold. The first 306 and last 59 fold
runs share the same source and font hashes. Their combined proof matches all
1,825 staged asset and metadata hashes in the payload manifest. Shared anchors
include a separately tested adjustment for fold 252. See the
[Edition clock proof](evidence/cutout-edition-clock.json) and
[anchor map](evidence/cutout-edition-anchors.json).

A clean detached checkout independently passed the full sweep and matched all
1,825 asset hashes. It also reran the JVM, Python and API 36 emulator suites,
lint, assembly and release checks. The
[independent report](evidence/cutout-independent-verification.md) includes the
fresh proof hash and observations for the random sample of 20 folds.
