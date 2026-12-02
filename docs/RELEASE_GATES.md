# Production release gates

**Production release is not approved.** The native Android preview is implemented;
shipping the complete almanac requires the evidence below. The canonical basis is
CODEX_HANDOFF.md §14–15 and the original REVIEW_LOG.md. Current test results,
artifact hashes and their limits are recorded in [Verification](VERIFICATION.md).

| Gate | Evidence now | Required to close |
|---|---|---|
| Native engineering | Installable debug APK; calendar, repository, sharing, renderer and UI checks; CI on `main` | Retain a passing final build and configure publisher-owned signing for the production AAB |
| Gate 0 art | Ten original Blender candidates, transparent light/dark exports, provenance and a review contact sheet | Artist review and recorded approval of all ten: paper construction, recognizable anatomy, consistent light/paper/camera, rights and foldability claims |
| Launch content | Canonical 366-subject Edition; explicit shared 31-day Prelude schedule; production validator and install-time pack | Approved Prelude artwork plus the next 90 days for both hemispheres. The January 2028 window requires **178** distinct Edition subjects, not just Northern 001–090 |
| Editorial | Eleven source-checked English notes; source ledger and identity checks | Complete and review every shipped note under 120 Unicode code points. The full Edition still has **355** missing notes |
| Clock | All 1,440 minutes × two themes × three reference masks pass the native sweep; fit/occlusion/fallback checks are implemented | Repeat with every actual production Edition and Prelude mask and retain a current asset/font/source-hashed production report; finish configuration and device checks |
| Localization | Each of seven app-copy ledgers has **185 drafts and six entries awaiting translation**. Reviewed-only catalogue loader, 397-row source templates per language and actual-package release checks | Complete and review English and seven required translations, including the shipped catalogue. Package the reviewed resources and test their screens and RTL behavior |
| Android devices | Automated Android runtime tests; Compose/Layoutlib screen inspection; real Canvas output | Pixel, Samsung, OnePlus/OPPO, vivo and Xiaomi acceptance for home/lock destinations, reboot, time/zone changes, accessibility and manufacturer restrictions |
| Battery and performance | Visible-only minute rendering, no continuous hidden loop; no physical measurement claimed | Identified mid-range device: repeated 24-hour static-wallpaper comparison, startup and frame measurements against the brief |
| Paid Play download | [Publisher checklist and regional pricing](PLAY_PAID_DOWNLOAD.md). The app opens all installed features offline and has no in-app checkout | Future paid listing and merchant setup. Check regional buyer price and tax previews, Play payment before install, same-account reinstall, updates and refund handling on a chargeable release |
| Name and commercial | [Preliminary primary-source research](COMMERCIAL_RESEARCH.md) records an Indian comparator price and a software-name collision lead | Founder and counsel naming and trademark decisions, name recall, keyword baseline and measurement of actual buyer response |
| Store and publisher | [Google Play launch package](../release/google-play/README.md) is the first launch priority. English (India) copy (rewritten 2 December 2026 for origami and paper-art search phrases, see the [discovery plan](../release/google-play/aso-plan.md)) and brand exports are prepared, and debug captures are retained as evidence | Approved artwork in the signed build and production phone captures, verified support contact/public policy, final Data safety/SDK review, developer-account requirements and approval before Console submission |

## Content production starts with review

AI-generated wallpaper studies and a 365-subject planning manifest live in
`assets/wallpapers/`. The user has authorized continuing the study library;
these images are not approved production art. The canonical brief excludes AI generation from final artwork;
these flattened images also lack the separately composited subject layers needed
by the app. Rights, foldability and production suitability remain unverified.
The 365-image plan omits catalogue No. 060, the leap-day fold; the full Edition
still requires all 366 subjects.

Review the [ten-candidate contact sheet](../content/gate0/contact-sheet.jpg) and
individual source records before producing hundreds of assets. No candidate or
supplied reference has been promoted to production. The studies are not certified
as physically foldable single-sheet designs. See [Content production](CONTENT.md)
for source, rights, approval and packaging rules.

The Prelude mapping is an explicit implementation decision: 31 shared pages from
1–31 December 2027, using canonical Northern December IDs 336–366 as the proposal.
Seasonal hemisphere mapping begins with Edition 2028. Its schedule remains
unapproved and cannot substitute for its own artwork, notes or review.

## Enforced build gates

`preReleaseBuild` depends on all three checks:

1. `verifyReleaseContent`: every shipped asset plus the required forward window,
   canonical identity, notes/sources, variant checksums, rights and recorded approval.
2. `verifyReleaseClock`: a production-scope render report covering every packaged
   subject, both themes and all 1,440 minute values, with current source/font hashes.
   A reference-scope report cannot unlock production.
3. `verifyReleaseLocales`: native review records, exact reviewed packaged text,
   locale configuration, English source-review hashes, and reviewed catalogue
   translations for the actual shipped Edition/Prelude window.

These checks currently reject production packaging. The rejection is intentional,
and is recorded in the verification evidence. Editing a single top-level approval
flag cannot satisfy the asset, provenance, source, review and coverage checks.

## External evidence

Use [Device acceptance](DEVICE_TESTS.md) to record observed results. OEM
lock-screen support and battery equivalence require physical devices. Checkout,
redownload and refunds require a future Play release. Draft translations require
native language review. The current preview is suitable for engineering and
design review.
