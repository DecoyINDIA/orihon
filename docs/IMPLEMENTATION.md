# Implementation ledger

Repository: https://github.com/DecoyINDIA/orihon · branch: `main`.
Each completed task is validated, committed, and pushed separately. All work is
traceable to [the canonical handoff](../CODEX_HANDOFF.md). Unverified external
requirements remain open.

## Install-day Year Book

- Today and wallpaper resolve the phone's current month and day in the shared
  almanac. The catalogue year is used for asset paths and saved data.
- Android's first installation timestamp sets the first local book date, which
  is saved across app updates and changes of time zone. Earlier dates are
  omitted from the Year Book. January starts the next calendar-year view.
- Approved Prelude content retains its December 2027 window. Without an
  installed Prelude, the daily almanac runs through that month.

## Production interface

- Today, Year Book and Settings are the three tabs. Settings keeps the wallpaper
  clock in view while layout, typeface, date and Almanac controls scroll.
  Advanced controls are contextual. Auto handles its occlusion budget without
  a separate slider. Saved clock and framing values carry forward. With no
  available fold, Settings uses an original paper sailboat labeled **Sample
  artwork**. Its asset lives outside the Edition and Prelude asset trees.
- Today has one wallpaper application action while available art is ready and
  Orihon live wallpaper is not detected. Settings can reopen the Android picker
  after installation. The picker owns live destinations. Its draft stays
  separate from the current live selection until confirmation. A static apply
  reports an Android write failure separately from a local history write failure.
- Reminders expose a time only when enabled. About combines credits, privacy
  and support. Navigation icon facets, the selected tab and option backgrounds,
  enabled switches and active slider tracks use Lilac Mist with ink indicators.

## Artwork verification without review controls

- Today and Year Book follow the daily schedule in the normal app. Earlier
  debug selections cannot override Today, sharing or the live wallpaper.
- The [artwork review build](ARTWORK_REVIEW.md#assemble-the-private-artwork-review-apk)
  stages the full candidate pack through a debug-only Gradle property. It uses the
  same daily flow as the app. The standard debug APK bundles reference assets
  for instrumentation that explicitly requests them. Candidate clock sweeps
  still use the separate validation input.

## Rice Paper and Lilac Mist review

[Scope, asset mapping, emulator captures, verification and open review work](PALETTE_REVIEW.md).
The owner subsequently requested the original clock colours and a more visible
Rice Paper texture; both were restored in the follow-up build. The owner later
changed the Rice Paper base from `#F5F2E9` to `#F0EAD6`.

- Existing paper surfaces, creases, controls, wallpaper rendering and thumbnails
  use Rice Paper and Lilac Mist. The renderer maps existing artwork at draw time,
  retaining its shapes, masks and source files. This is a review treatment, not
  approval of any candidate artwork.
- The supplied unicorn image is used for the launcher, welcome and shared-card
  branding; a derived monochrome mask is used where Android requires one.
- The requested pair does not meet text contrast requirements. Production
  accessibility acceptance and physical-device review remain open.

## Year Book and Settings review

- Year Book shows the selected artwork as a single fitted wallpaper preview
  during artwork review. The review preview is read-only, and the actual
  daily calendar opens when the schedule begins. Past dates show status only.
- Settings starts with page order. First-run time-zone detection and the saved
  hemisphere continue to determine the almanac.

## Gallery Plate review

- The [exact APK, installed checksum and test evidence](VERIFICATION.md#4-december-2026-gallery-plate-review-apk)
  accompany this implementation.
- [Three phone-size studies and the reference board](redesign/README.md) establish
  a full-width artwork plate, editorial caption and single Apply action. The
  full Home preview uses the device aspect ratio and links to the pinned Clock
  editor. Welcome, Year Book and Settings use the same quieter paper hierarchy.
- The [Edition artwork audit](ARTWORK_REVIEW.md) records asset identity, integrity
  and editorial findings for all 366 folds. The review pack replaces the old
  No. 060 stand-in with a layered candidate. The other 365 assets are retained.
- Subject framing uses the visible mask to fit each silhouette around 57.5% of
  screen height. Vertical position and centered zoom are saved together, with
  a separate reset. Artwork with no usable mask keeps its authored framing.
  The plate stays fixed during framing. Auto keeps its baseline clock geometry
  and can bring digits forward for readability. Behind the paper is the
  default and fits the clock to the current subject silhouette, including
  framing changes. The optional manual setting restores direct vertical control.
- Saved ISO date selections fall back to Long. Other clock settings are read
  as before. New picker drafts stay separate from the installed engine until
  confirmation. Static Apply checks Android's returned wallpaper ID.
- The [clock lifecycle investigation](evidence/clock-lifecycle.md) records the
  reproduced defect, the surface selection and unlock broadcast fixes, and
  the limit of emulator evidence.

## Phone review fixes

- Welcome, Today, Year Book, Clock and Settings share the folded icon family,
  grained paper surfaces, lit creases and offset shadows. Wallpaper subjects
  and plates use the existing full Edition review pack.
- First-run setup goes from Welcome directly to wallpaper setup. A recognized
  Southern place ID suggests South. Equatorial, shared and unrecognized IDs
  default to North. The choice is saved locally and remains editable in
  Settings after travel, relaunch or an app update.
- The two new offline clock faces are IBM Plex Mono Medium and Barlow Condensed
  Medium. Preview and live wallpaper share the font mapping. Existing face IDs
  and saved preferences carry forward.
- Clock places the wallpaper in a fixed panel above the controls in portrait.
  Wide layouts put the preview beside the controls. Only the controls scroll.
- The [review APK and emulator evidence](VERIFICATION.md#4-december-2026-phone-fixes-review-apk)
  record the source commit, checksum, artwork comparison and results for all
  four fixes. Physical-phone acceptance and non-Latin numeral rendering remain
  unverified. The APK and screenshots are retained locally in the ignored build tree.

### Wallpaper setup and Apply audit

Reviewed the Android UI, wallpaper service, repository and Android APIs. The
findings describe the existing flow and the changes needed before release.

| Where | What repeats or diverges today |
|---|---|
| Welcome and setup (`Welcome.kt`, `Onboarding.kt`) | Welcome offers **Skip setup**. The wallpaper step offers **Explore Orihon first**, which completes setup, and **Set today’s fold**, which completes setup and opens Android’s live picker. A user who skips setup or cancels the picker can be asked to set the wallpaper again on Today. |
| Today (`TodayScreen.kt`, `OrihonApp.kt`) | **Set as wallpaper** stays visible even when Orihon’s live wallpaper is active. It opens an app sheet with three choices that mix destinations with rendering modes. The live Home choice can then open Android’s picker, where a destination can be asked again. With Orihon already live, the same choice refreshes the page without reopening the picker. Lock and Both set a static image directly, and Both can replace the live wallpaper on Home. |
| Year Book fold detail (`OrihonApp.kt`) | **Set this fold as wallpaper** uses the live route directly and bypasses Today’s destination sheet. Picking a past fold is a distinct action. It can use the same Apply flow if it preserves the selected fold. |
| Settings (`SettingsScreen.kt`) | The hemisphere override remains here. Welcome opens wallpaper setup directly. |
| Today navigation (`TodayScreen.kt`, `OrihonApp.kt`) | **Open your Year Book** and the **Year Book** bottom tab open the same destination. Review whether the extra Today shortcut earns its space. The artwork review build’s **Next wallpaper** and Home double-tap are debug controls for cycling artwork, separate from Apply. |

#### Apply correctness

| Priority | Finding | Impact |
|---|---|---|
| High | [Picker result handler](../app/src/main/java/com/orihon/app/ui/OrihonApp.kt#L90) ignores the activity result and asks whether Orihon is live on Home. The same Home-only check gates the short circuit before picker launch. | A device that installs Orihon live on Lock only can land on the cancellation branch and lose its staged selection if the engine has yet to commit it. If Home already uses Orihon, the app takes the refresh path and skips the picker, so that action cannot change the destination. Reopening the picker for an existing install would also require distinguishing cancellation from an unchanged Home install. |
| High | [Static setter](../app/src/main/java/com/orihon/app/platform/WallpaperActions.kt#L39) discards the ID returned by `setBitmap`. [Android documents zero as failure](https://developer.android.com/reference/android/app/WallpaperManager#setBitmap(android.graphics.Bitmap,%20android.graphics.Rect,%20boolean,%20int)). | An unsuccessful static write can show success and commit history. Both can also save the proposed Shuffle draw and active page even though Android kept the previous wallpaper. |
| High | A [staged live request](../app/src/main/java/com/orihon/app/data/OrihonRepository.kt#L174) is visible to all of Orihon’s non-preview engines, and the first posted matching frame can commit it. | If Apply starts reopening the picker on an existing install, the current engine can commit an archive selection or Shuffle draw before the user confirms the new destination. Keep picker staging preview-only until verification of that request. Preserve post-render commit for ordinary daily rotation. |
| Medium | [Static Apply](../app/src/main/java/com/orihon/app/ui/OrihonApp.kt#L113) always stages the current page. It writes to Android before committing app state, and Lock and Both remain selectable despite the capability message. | Reusing this handler from the Year Book would apply the wrong fold. A failed local save after a successful Android write can leave the phone changed while the app reports failure. Gate every route on policy and art availability, carry the exact selected fold through the request, and distinguish Android success from a local save failure. |

On API 34 and later Android offers [per-destination live wallpaper
queries](https://developer.android.com/reference/android/app/WallpaperManager#getWallpaperInfo(int)).
Use the Orihon service component to identify an install and refresh status on
return from the picker or system settings. On AOSP Android 13 the [wallpaper
service requires a privileged read or broad package
visibility](https://android.googlesource.com/platform/frameworks/base/+/refs/heads/android13-release/services/core/java/com/android/server/wallpaper/WallpaperManagerService.java#2414).
Orihon does not declare either permission. Treat an unverifiable result as
unknown and keep an Apply entry available. Keep the picker result, destination
query and successful engine presentation distinct when deciding whether a
particular request succeeded.

#### Flow and acceptance

Use one **Apply** action when Orihon needs to be installed as wallpaper, when
the user changes its destination, or when they explicitly choose a past fold.
Reveal **Home only**, **Lock only** and **Both** after tapping Apply. Use one
shared flow and give each destination choice a single owner. Android’s public
[live wallpaper intent](https://developer.android.com/reference/android/app/WallpaperManager#ACTION_CHANGE_LIVE_WALLPAPER)
opens a system preview for confirmation and takes the wallpaper component as
input. Android should own the destination choice for live wallpaper. Offer
app-owned choices only for explicit static application, and label them with
what changes. **Lock only** should preserve Home. **Both** as a static choice
replaces Home’s live clock and daily rotation with the same fixed paper image
on both screens. Verify the system picker’s available live destinations across
supported devices before naming them in the app.

Once Orihon’s live wallpaper is active, new available daily folds already
render automatically on the live surface. Remove the routine Apply prompt from
Today in that state and keep a single place to change the destination. Verify
first apply, skipping setup, cancelling and retrying, each supported destination,
and an offline day change. Repeat cancellation while an Orihon engine is
already installed, check cancellation and retry with a selected past fold, and
check that neither cancellation nor archive selection consumes a Shuffle draw.
For a static set, exercise both a zero return and a local save failure after
Android accepts the image. Check external wallpaper replacement, app recreation
while the picker is open, and both sides of the API 34 query boundary.

Existing tests cover repository staging and cancellation, reference-page
preservation for static Lock, and rendering from a different local date. They
simulate wallpaper results. Prior Android 16 emulator evidence covers Home live
installation and offline rotation. A read-only emulator check during this audit
also showed Orihon’s service assigned to Home and a separate system image
assigned to Lock. Picker cancellation, destination changes and the OEM matrix
remain open. See [Verification](VERIFICATION.md) and [Release gates](RELEASE_GATES.md).

## Standalone light app

The Android package is `com.orihon.app`. The Compose palette uses Kozo and Ink.
`BuildConfig.PAPER_VARIANT` selects the wallpaper, thumbnail and share artwork.
The obsolete theme field is ignored on load and omitted from subsequent saves.
The Inline clock defaults to Fraunces Light at 18% of the screen height. Content commands
default to `--variant light`. [Split checks](../SPLIT_PLAN.md) record the current
verification. The stock debug APK packages only the three light references.

## Phone artwork review

`orihon.artworkReviewDir` selects a local cutout pack for the artwork review
debug build. The full Edition pack contains 365 light study cutouts with their
plates and the existing procedural No. 060 Red-eyed Tree Frog candidate with
the plain paper backdrop. Today and the live wallpaper share one persisted
selection. The Today button and Home double-tap advance it in catalogue order and wrap at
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
leads to optional wallpaper setup. The existing local onboarding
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
- Instrumentation can use the supplied art. Release validation requires approved
  content, fact sources, rights records, and the forward offline window.
- Default to home-screen clock depth. Lock depth is unavailable until the OEM
  behavior and system-clock configuration are verified on a real device.

The former stock debug build's Settings section was **Composition studies**, with **Crane**,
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
