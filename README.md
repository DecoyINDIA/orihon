# orihon

**A year, folded.**

A native Android page-a-day origami almanac, with a live clock behind the paper.
Kotlin · Jetpack Compose · offline core · no account · no advertising.

## Current build

The Android engineering preview is implemented and installable. It includes Today,
Year Book, Clock and Settings; three-step skippable onboarding; live and static
wallpaper flows; local history; deterministic Shuffle; signed Play receipt handling;
optional reminders; and offline fold, week and year share cards.

**This is a preview, not a production release.** It contains three clearly labelled
composition studies—Crane, Morpho and Lotus. Ten original paper-sculpture candidates
are included in the repository for art review; no production artwork is approved.
Eleven English field notes have recorded primary sources. Purchases are disabled
in the reference build. The app is English; each of seven additional languages
has 238 complete draft entries, with zero native approvals. Those languages are
not packaged or offered in the app's language configuration.

- [Verification and evidence](docs/VERIFICATION.md)
- [Preview screen renders](docs/SCREENSHOTS.md)
- [Implementation decisions](docs/IMPLEMENTATION.md)
- [Production release gates](docs/RELEASE_GATES.md)
- [Canonical product handoff](CODEX_HANDOFF.md) and [original review](REVIEW_LOG.md)

Completed tasks are committed and pushed directly to `main`.

## Build and try it

Requirements: JDK 17, Android SDK platform 37.1 and Build Tools 36.0.0. The included
Gradle wrapper pins the build toolchain. The app supports Android 8.0 / API 26 and
later, targeting API 36.

```sh
python -m pip install -r tools/content/requirements.txt
python tools/content/validate_content.py
python -m unittest discover -s tools/content -p 'test_*.py'
python tools/i18n/validate.py
python -m unittest discover -s tools/i18n -p 'test_*.py'
./gradlew :core:test :app:testDebugUnitTest :app:lintDebug :app:assembleDebug
```

Install `app/build/outputs/apk/debug/app-debug.apk`. Its application ID is
`com.orihon.app.debug`. Successful GitHub Actions verification runs upload the
preview APK and reports as workflow artifacts.

The preview starts with Crane. Under **Settings → Composition studies**, choose
**Crane**, **Morpho** or **Lotus**. Clock controls are available while viewing a
study. **Use today's real date** switches the app view back to the actual calendar.
Study views use their catalogue dates and do not add opened days to the Year Book.
All three subjects remain unapproved composition studies.

Edition 2028 starts on 1 January 2028. The free Prelude is scheduled for
1–31 December 2027, with the same 31 pages in both hemispheres; its mapping is
present, but its separately approved artwork is still missing. The real-date
view shows the corresponding upcoming-content or update state while pages are
unavailable.

The home-screen live wallpaper renders a working clock behind the subject and
pauses when hidden. Static wallpaper is paper only. Lock-screen controls and
support vary by phone; real OEM acceptance remains open.

## Calendar and ownership

Edition 2028 has 366 canonical identities, with separate hemisphere calendars.
Crane stays on 1 January and Arctic Tern on 31 December; Leap Fold is reserved for
29 February. The free wallpaper keeps its selected page until an explicit turn.
The Year is a one-time Edition purchase for automatic turns, clock customization,
the past-date archive and Shuffle. Verified rights are cached offline.

Shuffle persists an order per Edition and calendar year and excludes previously
lived subjects. An explicit archive revisit or return to the shared Almanac can
intentionally revisit a subject. Purchase inclusion uses the product Edition and
UTC receipt date; the detailed boundary behavior is covered by the core tests.
No fake purchase unlock is included in the reference app.

## Repository map

| Path | Purpose |
|---|---|
| `core/` | Deterministic calendar, entitlement, Shuffle and clock rules |
| `app/` | Compose UI, wallpaper renderer/service, local state, billing, reminders and sharing |
| `catalogue/` | Original 366-entry canonical catalogue |
| `content/` | Runtime catalogue, sourced notes, art studies, provenance and review records |
| `assetpacks/` | Install-time production content pack |
| `tools/` | Content, identity, localization and native clock verification |
| `design/reference/` | Original supplied compositions and generators |
| `docs/` | Verification, production gates, localization, privacy, support and device handoff |

## Production requirements

A release build deliberately fails until approved content, current production clock
proof and reviewed, packaged launch languages are present. The remaining work
includes Gate 0 art approval; the Prelude and a 90-day buffer for **both** hemisphere
calendars; sourced and reviewed field notes; native language review; real Play
purchase/refund tests; physical-device wallpaper, accessibility, performance and
battery evidence; and the publisher's naming, commercial and store decisions.

The three reference masks passing a clock sweep do not establish coverage for the
unproduced calendar. See [Release gates](docs/RELEASE_GATES.md) for the evidence
required to close each item.

powered by solver · [Project maintainer](https://github.com/DecoyINDIA)
