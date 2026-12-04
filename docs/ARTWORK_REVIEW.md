# Light Edition artwork review

## No. 060, the Leap Fold

The catalogue maps 29 February to the Red-eyed Tree Frog in both hemispheres.
The prior private full Edition APK packaged the correct fold under No. 060.
Its file hash matched the procedural Gate 0 mesh, the only subject supplied
without a study or a separate plate. There was no catalogue mix-up. The
simple symmetric geometry, pointed eye blocks and nearly textureless facets
were qualities of the supplied image. The two attachment files available in
the workspace show a Blue Morpho Clock screen and a crane Home screen.
The APK and catalogue establish the frog diagnosis independently.

The new private review pack replaces only No. 060 with an original,
text-directed OpenAI image generation candidate. The asymmetric crouch,
folded toe pads and subdued jade paper give the silhouette a clearer animal
pose. Beni eyes sit within the folded brow. The source was generated with a
transparent background and no uploaded reference. Offline processing
removed low-alpha noise, decontaminated soft edges and fit the subject into a
1440 px square using Lanczos. The 270 × 600 paper plate was made separately
with a smooth, top-left-lit gradient. The renderer supplies the cast shadow.
The old procedural files remain in the Gate 0 record.

| File | SHA-256 |
| --- | --- |
| [Generated source PNG](../content/cutout-review/sources/060-generated.png) | `922d15522ab5bc306a33ac49417a5ec6c2c9ede2d7c960bb6adf8c679299f189` |
| [Light subject WebP](../content/cutout-review/folds/2028/060/subject_light.webp) | `24f51a8ba6fa8fc573ce0f0a733853a3c22e733c584ac84e929fc9d1f8073f60` |
| [Light paper plate WebP](../content/cutout-review/folds/2028/060/backdrop_light.webp) | `03274e0c23b45f77ea25c4efa61829a0463fd7600979470730769d370ed57346` |

The matte is one connected component at alpha ≥128, has spare transparent
canvas on every edge, and retains the separated toes. Its own smooth plate
passes the plate-trace check and has a minimum 11.86:1 clock-zone contrast
against Ink. The before/after [art-only compositions](../build/artwork-audit)
are local 360 × 800 renders. Android screenshots, emulator conditions and
the delivered APK hash are recorded in [Verification](VERIFICATION.md).

The source tool is known. The exact image model version was unavailable.
Foldability, rights and production approval are open. This is a candidate
for the original light app. The other paper variants were outside this review.

## All 366 subjects

Compared all 366 prior APK subject hashes and 365 plate hashes with the
staged metadata; all matched. Checked the catalogue number, family and name,
the 365 source hashes, bitmap formats, dimensions and transparent margins.
The procedural frog was the sole lossy subject and the only fold without a
plate. The other 365 subjects and their metadata and plates are byte-identical
in the new review pack. All study source files were preserved.

Opened eight full-Edition contact sheets made from the light subjects and
plates. These offline sheets are available in the local ignored
`build/artwork-audit/` directory. Cross-checked them against the previously
recorded [per-fold comparison and edge review](evidence/cutout-triage.md).
That earlier review recorded 183 folds with observations affecting the light
variant. At the alpha ≥128 threshold, 32 masks span less than 55% of the
square canvas width. No light plate was below the recorded 4.5:1 minimum.
The plate number measures background contrast and does not test clock
occlusion at the new framing.

| Priority | What to inspect | Examples and disposition |
| --- | --- | --- |
| High | Missing support or detached debris | The Common Raven (076) has curled feet with its source rock removed. The Harpy Eagle (165) retains an isolated fragment. Indian Pitta (214) has detached pieces below the feet that remain visible at composition size. Revisit the source pose or correct the matte against the source before approving. |
| High | Material appearance | The Periodical Cicada (182), Glasswing Butterfly (324), Green Orchid Bee (325) and Rainbow Scarab (355) trend toward glass or metal. Some source studies need a new paper treatment. Changing scale cannot restore matte fibres or turn a rendered reflection into a crease. |
| High | Missing or rough thin detail | Common Pond Skater (033), European Mantis (091) and Giant Prickly Stick Insect (195) expose fragile leg or antenna tips. Red-crowned Crane (001) has stair steps at fine wing tips. Check masks at 200% and again at full-phone scale before wallpaper acceptance. |
| Medium | Inconsistent use of props | Some birds retain a separate branch or a rock while others hover in a gripping pose. A supporting structure needs to read as an intentional part of the paper sculpture and remain coherent when the fold moves. |
| Medium | Framing axis | Magnificent Frigatebird (006) and Northern Gannet (228) need their wing tips protected. Cyclamen (005) and English Lavender (207) need room along the vertical axis. Blue Whale (320) is particularly shallow and can fill the width while retaining generous vertical paper. |
| Medium | Truncated sources and retained shadows | Saguaro Blossom (134) has a hard truncation at the stem. Ring-tailed Lemur (030) was previously flagged for a retained dark contact edge. A clean plate and a separate subject solve different problems; a zoom control cannot repair an incomplete source or an attached shadow. |

All 366 folds in the new private pack have an independent transparent subject
and a separate paper plate at runtime. The original study PNGs are flattened
source material. Independent framing works on their derived cutouts. A
flattened-only source needs a separately validated matte and clean plate before
it can support the same control.

At 1080 × 2400, the estimated median visible mask width grew from 64.9% to
76.9% of the viewport. The framing uses the silhouette bounds and centers them
at 57.5% of the viewport height on Home. Magnificent Frigatebird grew from
78.8% to 90.8% wide, Cyclamen from 38.7% to 55.1%, and Common Raven from
64.8% to 76.8%. The height limit holds English Lavender to 45.0% wide so
the complete stem stays visible. These are mask measurements.

No approved production fold was available. This review leaves the
[rights, art acceptance and production content gates](RELEASE_GATES.md)
open. Close them with a named reviewer, dated approvals and provenance,
along with a new clock sweep over the approved images and final framing.

## Assemble the private artwork review APK

Start with the 365 verified local study folders generated by the
[cutout workflow](CONTENT.md#study-cutout-contract). Use the tracked review
candidate for No. 060. Each folder needs its light subject, light plate and
metadata. From the repository root in PowerShell:

```powershell
$ErrorActionPreference = 'Stop'
$review = 'build/excellence-review/full-edition'
$studyFolds = 'build/cutout-verified/folds/2028'
$frog = 'content/cutout-review/folds/2028/060'
foreach ($number in 1..366) {
    $id = $number.ToString('000')
    $source = if ($number -eq 60) { $frog } else { Join-Path $studyFolds $id }
    $target = Join-Path $review "folds/2028/$id"
    New-Item -ItemType Directory -Force $target | Out-Null
    foreach ($file in 'subject_light.webp', 'backdrop_light.webp', 'meta.json') {
        Copy-Item -LiteralPath (Join-Path $source $file) -Destination $target -Force
    }
}
./gradlew :app:assembleDebug "-Porihon.artworkReviewDir=$review"
```

The output is `app/build/outputs/apk/debug/app-debug.apk`. Use a dedicated
ignored review pack directory as shown. Production packaging takes its own
approved inputs.
