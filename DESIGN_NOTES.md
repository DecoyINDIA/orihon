# Orihon redesign notes

Historical redesign record for audit base `99619d5`. Its palette and launcher descriptions predate the [Rice Paper and Lilac Mist review](docs/PALETTE_REVIEW.md). This is the light app, `com.orihon.app`. Jetpack Compose and Material 3, compile SDK 37.1, target 36, minimum 26. One activity owns four saved tabs and modal state. Android owns wallpaper, share, notification permission and reminder-time dialogs.

| Route | Before |
| --- | --- |
| Welcome and setup | Modal welcome with a closing crease, then hemisphere and wallpaper setup with skip paths. |
| Today | Wordmark, edition, date, live depth-clock sample, field note and scrolling Apply, Share and Year Book actions. Missing art, rollback, expired edition and Shuffle exhaustion already have copy. |
| Apply | Destination sheet, system live picker and app-owned static choices. Results use a snackbar. Existing destination and confirmation limitations are tracked in the implementation ledger. |
| Year Book | Month chips, lazy grid of lived, missed, future and leap-day pages, weekly and annual sharing. Fold detail opens a sheet with Field Notes and archive Apply. |
| Clock | Scrolling live clock sample, choice chips, sliders, switches and reset. |
| Settings | Rotation, hemisphere, reminders, optional study controls, About and Privacy dialogs, support and quiet solver credit. |
| Purchase | Paid download happens in Google Play. There is no in-app paywall or billing route. |

Existing chrome uses Kozo, Washi, Ink, Sumi, Bone and one Shu marker with Fraunces and Instrument Sans. Four 24 dp outlined vectors represent page, book, clock and settings. Chip checkmarks, slider handles, switch thumbs and sheet grips come from Material. Launcher foreground/monochrome and Android-controlled icons sit outside the redesign. There is no favourite action.

Use a warm kozo binding with uncoated leaves, a fine repeating fibre texture and a top-left key light matching the art. Three levels are stock, lifted leaf and stacked leaf. The cut edge goes down and right. Folded corners identify active index tabs and liftable slips. Use one vertical crease for the Today reveal while the clock remains part of the composed sample. A diagonal corner peel was the alternative. A straight hinge better preserves the rectangular artwork and needs less overdraw. Artwork tones may enter the unprinted Today mounting area as a pale tint. The canonical ink and paper colours remain on text-bearing controls.

Test risks include decode churn in the grid, motion starting before the image is ready, hit targets inside a scrolling list, alignment at 200% text and falsely equating emulator timing with physical device results. Reuse the existing renderer and keep the new surfaces on the Compose side of the artwork and Apply boundaries.
