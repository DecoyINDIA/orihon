# Rice Paper and Lilac Mist review

This is the historical palette review. Version 0.1.1 removed the artwork
recolouring described below. [Current artwork rendering](IMPLEMENTATION.md#rice-paper-and-lilac-mist-review)

The owner subsequently changed the Rice Paper base from `#F5F2E9` to
`#F0EAD6`. Earlier captures and artwork exports document the prior base. The updated
[Today capture](evidence/palette-review/rice-f0ead6.png) comes from the stock
debug build on the isolated Android 16 emulator; its APK SHA-256 is
`165846f237ad4db680c044596f5e1750feeb72d27ce5f021e5392bf6ec26a61d`.
The debug build, app JVM tests and core tests passed after the update.

This record describes the identity and palette update implemented in commit
`0bb4777` on 6 December 2026. The owner requested that the existing interface
and origami geometry be preserved, with an intended 90% Rice Paper and 10%
Lilac Mist composition, a subtle washi texture, and the supplied unicorn image
used as the logo. When asked about legibility, the owner explicitly chose the
two specified colours for interface text and controls. The owner subsequently
requested that the original clock colour remain unchanged and that the Rice
Paper texture be visible.

This is an engineering review treatment. The 90/10 visual balance has not been
measured across screens or the artwork collection. Shading, antialiasing,
translucency and the supplied image produce intermediate pixel colours; the
supplied image itself retains its original photographic shading. No new fold
art was generated or approved by this change.

## Palette and surfaces

| Role | Colour | Implementation |
| --- | --- | --- |
| Rice Paper | `#F0EAD6` | Principal light surface and wallpaper fallback. |
| Lilac Mist | `#D9C9E8` | Accent, control and text colour; also the other endpoint of the artwork treatment. |
| Texture | Rice Paper and Lilac Mist | Compose paper surfaces use a deterministic, low-opacity 64 × 64 repeated fibre tile. Wallpaper backgrounds use the shared grain asset after colour mapping. |

The existing [theme](../app/src/main/java/com/orihon/app/ui/Theme.kt) retains
legacy token names, but their values now point to the review colours. The
[paper components](../app/src/main/java/com/orihon/app/ui/Paper.kt) retain the
existing edges, shadows and folded corners. Fraunces and Instrument Sans, page
layouts and the existing navigation geometry remain in place. The original numeral colour picker is restored: `AUTO` uses the original ink
colour on the light, palette-mapped background, and `SHU` uses the original
vermilion. Existing saved values continue to work. The paper fibre treatment
was strengthened after the owner observed that it was not visible.

The palette is intentionally low contrast. The two specified endpoints have
a WCAG relative-luminance contrast ratio of approximately **1.30:1**, below
4.5:1 for normal text and 3:1 for large text. Translucent content and colour
mapping can reduce contrast further. This is not an accessibility pass; see the
[release gates](RELEASE_GATES.md).

## Artwork rendering

[WallpaperRenderer](../app/src/main/java/com/orihon/app/platform/WallpaperRenderer.kt)
uses a colour matrix when drawing the cached plate and subject layers. It maps
source luminance toward the two palette endpoints while preserving alpha, the
source silhouette and placement. The same renderer supplies the wallpaper,
app preview and static export. The [thumbnail](../app/src/main/java/com/orihon/app/ui/Components.kt)
and weekly [share card](../app/src/main/java/com/orihon/app/sharing/ShareCards.kt)
use the same matrix. Source cutouts, plates, metadata and masks are not
rewritten, and calendar, Shuffle and entitlement rules are unchanged.

The `PAPER_MATRIX` is a runtime display treatment, not a new source-art
collection. Existing backdrop-analysis metadata and prior clock contrast reports
were calculated under the former palette and do not establish legibility under
this treatment. Existing candidate artwork and provenance remain subject to
their original approval and rights gates. Check subject recognition, folds,
shadows and clock overlap on actual screens before accepting the treatment.

## Logo and exports

The uploaded image was converted to the bundled 512 × 512
[`orihon_logo.png`](../app/src/main/res/drawable-nodpi/orihon_logo.png), with
near-black outer pixels replaced by Rice Paper. Its SHA-256 is
`0277eb55110d5c8056b583360da8d30aa3333b479807df54a49e635b319c72cb`.
The image is used in the welcome screen, shared-card header and adaptive launcher
foreground. A derived alpha image supplies the Android monochrome launcher layer
and notification small icon. Android launchers choose their own masks and may
display the monochrome derivative differently; those outputs need device review.

The current Play listing package contains an updated
[512 × 512 icon](../release/google-play/en-IN/icon.png) and
[1024 × 500 feature graphic](../release/google-play/en-IN/feature-graphic.png).
The feature graphic was visually inspected locally. The older screenshots,
reference artwork, brand source files and previously recorded evidence are
historical material, not updated production captures. Logo rights and final
store acceptance remain open.

## Verification and limits

- `:app:assembleDebug` succeeded using JDK 17. The stock debug APK uses the
  three reference compositions, not the full artwork review pack.
- `:app:testDebugUnitTest` passed 23 tests; `:core:test` passed 59 tests.
  Renderer assertions were updated for the new palette while retaining the
  cropping, caching and clock-overlap checks. These are automated checks,
  not visual approval of the full collection.
- The first Gradle attempt used Java 21 and failed on the project's Java/Kotlin
  target mismatch; rerunning with JDK 17 succeeded.
- The first emulator review was blocked by an unresponsive Android system. A
  subsequent isolated Android 16 emulator review produced the captures below;
  no physical-device review or new instrumentation result is claimed.
- The locally built `app/build/outputs/apk/debug/app-debug.apk` had SHA-256
  `3cd30f616d445720fdf9f006485d7894d7f05f1d26322b238f753c775fa2512b`
  at the original check. It predates the clock and texture correction. Build
  artifacts are local and can be replaced by later builds.

## 6 December emulator follow-up

A clean `sdk_gphone64_x86_64` Android 16 emulator (1080 × 1920, 420 dpi,
`BE2A.250530.026.F3`) ran the corrected stock debug build. Its APK SHA-256 was
`703f57f7469e78a4f39ab3407ec782a108c721a8de2614201c9f656f1decc8e8`.
The build contains the three reference composition studies, not the full
artwork review pack. The app opened, navigation across the four tabs worked,
and selecting Inline and Stacked changed the preview. Android's picker applied
the live wallpaper to Home; the emulator showed the crane and original ink
clock. The first attempt on the earlier build briefly showed a clock without a
visible crane; the corrected build's later Home capture showed both. This is a
limited smoke test, not a root-cause finding or a physical-device acceptance.

- [Today](evidence/palette-review/today.png) · [Clock](evidence/palette-review/clock.png)
- [Settings](evidence/palette-review/settings.png) · [Home wallpaper](evidence/palette-review/home.png)

The paper texture and dark clock are visible in the captures. Lilac UI text and
the pale folded artwork still have low contrast against Rice Paper. The stock
build assembled, 59 core JVM tests passed, and the app JVM tests include a
regression check for the original clock colours. A first texture implementation
crashed on Android because its bitmap was immutable; it was corrected and the
subsequent build opened normally. No physical phone was connected.

## Remaining review

1. Resolve the text and control contrast gate with the owner before production;
   test any approved treatment for accessibility rather than assuming it passes.
2. Review Welcome, Today, Year Book, Clock, Settings, share cards, Home and Lock
   wallpaper, and the system picker on physical devices. Include large text,
   screen readers, launcher icon masks and the monochrome notification icon.
3. Inspect representative folds and the full intended collection for recognition,
   shading, grain and the intended colour balance. Repeat clock legibility and
   overlap checks against the actual approved assets and final palette.
4. Review the uploaded logo's rights and the store exports; replace historical
   screenshots with honest captures of an approved build before submission.
5. Close the independent art, provenance, localization, device, performance,
   commercial and publisher gates listed in [Release gates](RELEASE_GATES.md).
