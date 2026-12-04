# Implementation ledger

Repository: https://github.com/DecoyINDIA/orihon · branch: `main`.
Each completed task is validated, committed, and pushed separately. All work is
traceable to [the canonical handoff](../CODEX_HANDOFF.md). Unverified external
requirements remain open.

## Next session: clock customization and navigation feedback

Recorded 4 December 2026 from the user's phone screenshot and feedback. These
are requested changes, not implemented or verified outcomes.

1. **Keep the clock preview visible.** On the Clock customization page, pin the
   live wallpaper preview while the settings below it scroll independently. Size
   the preview and options area proportionately so the preview and several
   controls are visible together, including on smaller screens. Preserve the
   wallpaper's proportions and live updates as settings change; check the full
   scroll range, system insets, accessibility and larger text. Currently
   `ClockScreen.kt` scrolls the header, 240 × 374 dp preview and controls as
   one column. The supplied screenshot shows the preview disappearing as the
   settings are scrolled.
2. **Add bottom navigation icons.** Find relevant bottom-navigation examples on
   Mobbin in the next session and use them to guide a cohesive, legible icon for
   each of Today, Year Book, Clock and Settings. Retain clear labels and selected
   state, and check touch targets and accessibility. The present navigation in
   `OrihonApp.kt` has text labels and a selection line, but no icons. Mobbin
   provides interface references; verify the source and licence of any icon
   assets before use. No Mobbin references or icons have been selected yet.
3. **Offer more clock font choices.** Review the existing four choices—Fraunces
   Light, Fraunces Soft, Instrument Sans Medium and Fraunces Italic—and propose
   additional distinct, readable clock fonts. The current choices are wired in
   `ClockScreen.kt`, `core/Clock.kt` and `WallpaperRenderer.kt`. Keep fonts
   bundled for offline use, verify licences and numeral coverage, preserve
   saved selections, and check preview and wallpaper rendering. The canonical
   handoff §2.4 specifies the existing four faces as a MUST; reconcile any
   additions with the brand owner and update that brief when approved.

Validate the eventual changes on representative screen sizes and record actual
device evidence separately; the screenshot is feedback, not proof of a fix.

### Hemisphere setup feedback

The user does not want to be asked to choose a Northern or Southern Hemisphere
during setup. For the next session, investigate deriving the Almanac hemisphere
automatically from the device time zone (for example, its time-zone ID), without
location permission or a setup question. A UTC offset or abbreviation alone is
not a reliable hemisphere indicator: time zones can share offsets across
hemispheres, and a device time zone may not match the user's location. Decide and
document a simple fallback for ambiguous or unavailable data, and check how time
zone changes and existing saved choices should behave. Do not claim the inference
is exact. Shuffle does not use the hemisphere's daily mapping.

This is a requested change, not implemented. The canonical handoff currently
requires a suggested and user-selectable hemisphere during onboarding (§6.2);
reconcile that instruction with this newer user request when implementing it.

### Wallpaper setup and Apply audit

Reviewed the Android UI, wallpaper service and repository. The findings below
describe the current code. The simplified flow is a request for the next session.

| Where | What repeats or diverges today |
|---|---|
| Welcome and setup (`Welcome.kt`, `Onboarding.kt`) | **Skip setup** appears on both screens. The wallpaper step also offers **Explore Orihon first**, which uses the same finish action as **Skip setup** on that screen. **Set today’s fold** finishes onboarding and opens Android’s live picker directly. A user who skips setup or cancels the picker can be asked to set the wallpaper again on Today. |
| Today (`TodayScreen.kt`, `OrihonApp.kt`) | **Set as wallpaper** stays visible even when Orihon’s live wallpaper is active. It opens an app sheet with three choices that mix destinations with rendering modes. The live Home choice can then open Android’s picker, where a destination can be asked again. With Orihon already live, the same choice refreshes the page without reopening the picker. Lock and Both set a static image directly, and Both can replace the live wallpaper on Home. |
| Year Book fold detail (`OrihonApp.kt`) | **Set this fold as wallpaper** uses the live route directly and bypasses Today’s destination sheet. Picking a past fold is a distinct action. It can use the same Apply flow if it preserves the selected fold. |
| Onboarding and Settings (`Onboarding.kt`, `SettingsScreen.kt`) | Both offer a hemisphere choice. The earlier feedback above calls for removing the setup question and deriving a default from the device time zone. |
| Today navigation (`TodayScreen.kt`, `OrihonApp.kt`) | **Open your Year Book** and the **Year Book** bottom tab open the same destination. Review whether the extra Today shortcut earns its space. The artwork review build’s **Next wallpaper** and Home double-tap are debug controls for cycling artwork, separate from Apply. |

Use one **Apply** action when Orihon needs to be installed as wallpaper, when
the user changes its destination, or when they explicitly choose a past fold.
Reveal **Home only**, **Lock only** and **Both** after tapping Apply. Use one
shared flow and give each destination choice a single owner. Android’s public
[live wallpaper intent](https://developer.android.com/reference/android/app/WallpaperManager#ACTION_CHANGE_LIVE_WALLPAPER)
opens a system preview for confirmation and takes the wallpaper component as
input. Check the available destinations on supported devices before promising
that all three can be applied directly. Keep the Home depth clock and the
paper-only lock presentation where supported, with a clear indication if a
route sets a static image that will stay on the same fold.

Once Orihon’s live wallpaper is active, new available daily folds already
render automatically on the live surface. Remove the routine Apply prompt from
Today in that state and keep a single place to change the destination. Verify
first apply, skipping setup, cancelling and retrying, each supported destination,
and an offline day change. Check that Lock only preserves Home, Both provides the
behavior its label promises, and archive selection or picker cancellation does
not accidentally consume a Shuffle draw. Existing Android 16 emulator evidence
covers the Home live picker and automatic rotation. See [Verification](VERIFICATION.md)
and [Release gates](RELEASE_GATES.md).

## Standalone light app

The Android package is `com.orihon.app`. The Compose palette uses Kozo and Ink.
`BuildConfig.PAPER_VARIANT` selects the wallpaper, thumbnail and share artwork.
The obsolete theme field is ignored on load and omitted from subsequent saves.
The Inline clock defaults to Fraunces Light at 18% of the screen height. Content commands
default to `--variant light`. [Split checks](../SPLIT_PLAN.md) record the current
verification. The stock debug APK packages only the three light references.

## Phone artwork review

`orihon.artworkReviewDir` selects a local cutout pack for the artwork review
debug build. The pack used for phone testing contains the 365 light subject
layers and paper plates derived from the originals. The missing No. 060 is
skipped. Today and the live wallpaper share one persisted selection. The
Today button and Home double-tap advance it in catalogue order and wrap at
the end without creating Year Book history. Android 16 emulator evidence
is in [Verification](VERIFICATION.md#4-december-2026-artwork-review-apk).
Physical launcher checks and production artwork approval remain open.

## Pre-split paired cutout and Inline clock update

| Scope | Current status |
|---|---|
| Candidate content | 365 Edition pairs and 31 separate Prelude exports. Fold 060 still needs both studies. |
| Renderer | Cover-fit study plates with shared grain, flat kozo/sumi fallback, separate theme masks and Inline default. |
| Verification | 1,051,200 candidate clock checks passed twice, including from a clean checkout. Content validation flagged 43 Edition folds and visual triage recorded findings on 247. |
| Release | Approved packs, production clock proof, native locale review and external acceptance remain pending. |

[Content workflow](CONTENT.md) · [Independent verification](evidence/cutout-independent-verification.md) ·
[Release gates](RELEASE_GATES.md)

## Paid-download update

The upfront Google Play purchase replaces the Edition purchase and restore flow
from tasks 03, 06 and 08. The first-run welcome reuses the old bottom sheet and
leads to optional hemisphere and wallpaper setup. The existing local onboarding
flag survives an app update and normal relaunch. All installed content and
features open offline. The [pricing worksheet and publisher checklist](PLAY_PAID_DOWNLOAD.md)
cover the future store configuration.

## Original preview ledger

| Task | Scope | Status |
|---|---|---|
| 01 | Import canonical brief, catalogue, reference art, and task/release ledger | Complete |
| 02 | Reproducible Android/Gradle project and CI | Implemented; debug build verified and CI workflow included |
| 03 | Calendar, leap years, hemispheres, entitlement, shuffle domain rules | Complete; 63 core tests including Prelude and rollover regressions |
| 04 | Content extraction, provenance, factual sources, validation, Gate 0 candidates | Implemented; 11 sourced notes, 10 candidates and 0 approved production folds |
| 05 | Local app state and offline repository | Implemented; automated integration coverage recorded in Verification |
| 06 | Today, onboarding, Year Book, Clock, Settings and purchase UI | Implemented; automated integration coverage recorded in Verification |
| 07 | Live depth-clock wallpaper, static apply and device capability handling | Implemented; automated integration coverage recorded in Verification |
| 08 | Purchase/restore, reminders, date/time/reboot handling | Implemented; automated integration coverage recorded in Verification |
| 09 | Fold, weekly, and yearly share cards | Implemented; automated integration coverage recorded in Verification |
| 10 | Accessibility, localization infrastructure, privacy and release materials | Implemented; automated integration coverage recorded in Verification |
| 11 | Build, automated checks, independent code review and fixes | Complete for the engineering preview: 128 tests and 8,640 reference-clock frames pass |
| 12 | Release readiness report and device-test handoff | Complete; external production gates remain open |

## Original preview verification snapshot

| Check | Result |
|---|---|
| Core JVM tests | 63 passed |
| App JVM tests | 21 passed |
| Content Python tests | 21 passed |
| Localization Python tests | 8 passed |
| Native reference-clock sweep | 8,640 frames passed: 3 subjects × 2 themes × 1,440 minutes |
| Final Android instrumentation run | 15 passed on the exact delivered APK; API 36 software ATD, 182.885 seconds |

The clock proof covers the three reference compositions. It does not approve
production art or establish coverage for the rest of the calendar. Detailed
artifacts and test scope are recorded in [Verification](VERIFICATION.md).

## Decisions

- Preserve the brand and commercial MUST requirements. No reference or generated
  candidate is labelled final art without recorded approval.
- Shuffle is a persistent permutation per Edition and calendar year. A fold cannot
  repeat in the same year; the next year may start a fresh permutation. This follows
  the user's no-repeat requirement and keeps purchased Editions useful permanently.
- Debug builds can preview the supplied art. Release validation requires approved
  content, fact sources, rights records, and the forward offline window.
- Default to home-screen clock depth. Lock depth is unavailable until the OEM
  behavior and system-clock configuration are verified on a real device.

The stock debug build's Settings section is **Composition studies**, with **Crane**,
**Morpho** and **Lotus** choices. **Use today's real date** returns the app view
to the calendar. Reference selections use the selected subject's catalogue date
and leave genuine opened Year Book history untouched.

## Prelude runtime decision

The underspecified December launch gift is implemented as 31 global Prelude
pages, shared by both hemispheres on each local date in December 2027. The
seasonal hemisphere split begins with Edition 2028 on 1 January. The proposed
mapping resolves canonical Northern December IDs 336–366. All Prelude assets,
notes, provenance, and manifest approvals are separate release gates; the mapping
is not content approval. The paid-download build rotates the shared Prelude
automatically and transitions to Edition 2028 when its artwork is available.

## Integration decisions and corrections

- Prelude is a 31-page **global** introduction on 1–31 December 2027. It uses
  the Northern December catalogue mapping as its editorial proposal, with separately
  approved assets. Seasonal hemisphere mappings begin with Edition 2028 on 1 January.
- A staged picker preview leaves the Shuffle draw unconsumed.
- A wallpaper change commits active page, Shuffle state, and lived history together
  after successful application/presentation. Setting lock-only static paper preserves
  an existing home live wallpaper.
- Today, live wallpaper, and share cards use the same proposed/confirmed selection.
  History records the actual subject seen; Shuffle views do not claim unrelated
  Almanac dates. New Shuffle choices exclude previous lived subjects. Explicit archive
  revisits and switching back to the fixed shared Almanac are intentional exceptions.
- The current preview is English. Hindi, Spanish, Brazilian Portuguese, German, French,
  Japanese and Indonesian translation files remain review drafts, excluded from the APK.
  Release preflight requires reviewed locale material before the specified global launch.

## Final audit corrections

- Welcome and skip actions stay outside the welcome sheet's scrolling body.
- Onboarding has a one-second closing-paper animation and respects disabled system
  animations. Final art and crease fidelity remain part of art-direction review.
- Fold names and sourced notes have one merged accessibility announcement. The
  reviewed catalogue loader preserves canonical identity and the source URL.
- App text, platform and reminder messages, and share captions use resources.
  The release validator checks packaged translations and review/source parity.
- Malformed JSON identity types, stale source text, missing native review and notes
  of 120 or more Unicode code points cannot become accepted catalogue translations.
- Rendered-screen inspection and final font-instance corrections are recorded in
  [Verification](VERIFICATION.md). Physical-device measurements and real Play
  transactions are not inferred from code or emulator results.
