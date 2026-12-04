# Orihon visual direction

[Visual reference board](reference-board.png) · [Incumbent Android Today capture](baseline-today.png)

Orihon already has a visual vocabulary in its paper colours, typefaces and vermilion page marker. The earlier Today screen put a wide border, stepped shadows and a folded caption card around the crane. On the 320 × 640 Android capture, only the top of the fold name fits above the pinned Apply action. The artwork and caption read as separate cards.

## What informed the studies

- **Accordion binding.** The Met's sample book gives folds a structural purpose. The repeated panels and board covers make the whole a single object. Use a single paper edge where regions meet, and carry a continuous reading margin through the page. [The Metropolitan Museum of Art's textile sample books](https://www.metmuseum.org/perspectives/asian-textile-sample-book)
- **A daily sequence.** Ken Ohara's year of paired images is experienced one panel at a time or read as a whole from the accordion. Today should present the day's fold as a complete encounter. The Year Book can let the sequence emerge through the collected pages. [Ken Ohara's *Self Portrait 365 / Part 1* at The Met](https://www.metmuseum.org/art/collection/search/913356)
- **Paper and light.** Richard Sweeney's sculptural pleats show form through changes in light and silhouette. Keep the most contrast and the clearest depth cues in the sculpture. App chrome can use shallow seams and hairlines. [*Above the Fold* artist profiles at the Japanese American National Museum](https://www.janm.org/exhibits/above-the-fold/artists/)
- **Exhibition labels.** Cooper Hewitt separates the object's identifying information from interpretation and provides adaptable type sizes. Keep the name, catalogue identifier and note in a reading order that survives wrapping. Give controls explicit labels and their own hit areas. [Cooper Hewitt Labs' accessible exhibition guide](https://labs.cooperhewitt.org/2018/accessible-exhibition-guide-delivering-content-to-all/)
- **Artwork detail on a phone.** DailyArt's iOS detail screen gives the artwork the larger share of the viewport and sets the title immediately below it. Cosmos places its share and save controls after the visual. Orihon uses that reading order and a single clear Apply action. [DailyArt on Mobbin](https://mobbin.com/screens/b3bec6d6-6c8e-4158-841a-e91e19436963) · [Cosmos on Mobbin](https://mobbin.com/screens/f8f533fa-73f5-453d-bbd8-ace3c3d65e3f)

The board uses original diagrams. The studies use Orihon's bundled Fraunces and Instrument Sans, and the same No. 001 Red-crowned Crane candidate subject and paper plate from the full Edition review APK. The crane remains a candidate. The mockups use static clock typesetting and include the actual emulator's system and navigation strips to show the available space.

## Today at 320 × 640

Each file is 320 × 640 pixels. The three frames were inspected at that size with the same fold, time, date and field note. They are layout studies. The separate baseline image is an unmodified Android emulator capture from the earlier [phone review](../VERIFICATION.md#4-december-2026-phone-fixes-review-apk).

| Direction | What holds at phone size | What gives way |
|---|---|---|
| [Gallery Plate](concepts/01-gallery-plate.png) | A slim masthead and a borderless 305-pixel artwork panel give the sculpture the first read. Name, reference, note and the two main actions fit below. | A long name or an enlarged note needs scrolling. The compact Preview label needs a full-sized touch target. |
| [Open Folio](concepts/02-open-folio.png) | The spine and title introduce the page before the fold. A text-first reader can understand the subject without interpreting the image. | The two-line title and early note leave a 249-pixel artwork panel and make its immediate impact depend on the name length. |
| [Pocket Almanac](concepts/03-pocket-almanac.png) | A separate calendar leaf makes the daily cadence unmistakable. The date is easy to scan. | The dark date band carries more visual weight than the 239-pixel artwork panel, and the Preview label interrupts the plate. |

**Selected direction — Gallery Plate.** The first view balances the daily date, the clock and the sculpture at the size where each is under the most pressure. The clock's contrast and the crane's edges remain strong without a thick frame. The label is placed directly below the plate, with the red page marker on the label. Wide birds can use the full width and tall subjects have room to breathe. The exact wallpaper framing still belongs in the dedicated live preview, which uses the renderer's full aspect and keeps controls outside the wallpaper pixels.

Carry the hierarchy across the app. Welcome leads with one fold and one invitation. Year Book reads as a series of plates with concise captions. A Field Note leads with the verified observation under the object label. Clock uses a pinned print with the editing controls below or beside it. Settings uses flat reading margins and section dividers. In all of them, paper edges mark real boundaries and the text can reflow independently of artwork.

## Installed Android review

The [verification record](../VERIFICATION.md#4-december-2026-gallery-plate-review-apk)
identifies the APK used for the Android 16 emulator captures. Preview and
Apply sit together on the fixed toolbar. The Home preview uses the target
wallpaper aspect ratio inside the system bars so the complete artwork stays
visible above the controls.

[Before Today](baseline-today.png) · [Gallery Plate Today](gallery-review/today-crane.png) ·
[Home preview](gallery-review/preview-crane.png) ·
[Welcome](gallery-review/welcome.png) · [Wallpaper setup](gallery-review/wallpaper-setup.png) ·
[Adjusted framing](gallery-review/clock-position-and-zoom.png)
