# Preview screen renders

These images render the actual debug Compose screen functions with Android
Layoutlib at a 390 × 844 dp viewport. They were regenerated after the static-font
and paper-palette corrections on 2 December 2026. Their source is commit
`02e43384d6ff7c6f08489e4f97bdd9b8e451f4ad`.

They show the individual screen content at its initial scroll position. The app's
navigation shell, system status/navigation bars and wallpaper picker are outside
these previews. Horizontally scrolling choices and vertically scrolling content
continue beyond the captured viewport. They are engineering review images, not
physical-phone captures or approved store screenshots.

The preview clock is fixed at 09:41 on 1 January 2028. A small in-memory preference
store isolates the renderer from device data, and the preview supplies the three
known reference asset IDs because Layoutlib does not enumerate the asset directory.
Metadata and artwork are still loaded through the real repository. This discovery
override is used only by debug preview code; device calls enumerate installed assets.
No purchase or production-content approval is simulated.

## Today

The Crane reference demonstrates the native depth-clock composition and sourced
English note. It remains an unapproved composition study.

![Today screen](screenshots/today.png)

## Year Book

The current available subject is visible while unopened pages retain their blank
state. The reference preview does not create lived history; the zero-page count
is intentional.

![Year Book screen](screenshots/year-book.png)

## Clock

Controls are open for the composition study. The layout and face rows scroll
horizontally; size, position and remaining controls continue below this viewport.

![Clock screen](screenshots/clock.png)

## Settings

The captured portion includes hemisphere, page order, theme and reminder controls.
The Edition and composition-study sections are farther down the same screen.

![Settings screen](screenshots/settings.png)

## Inspection and limits

Both implementation and root review inspected all four final images. That review
found and corrected the variable font's unintended heavy default and Material 3's
default lavender control colors. The fixed font instances and all theme color
roles now use the intended typography and paper/ink palette. This visual check
does not substitute for TalkBack, large-text, actual navigation, reduced-motion,
RTL, OEM lock-screen or battery acceptance. See [Verification](VERIFICATION.md)
and the [device workbook](DEVICE_TESTS.md).
