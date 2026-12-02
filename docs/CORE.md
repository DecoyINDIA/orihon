# Orihon domain rules

The `core` module is pure Kotlin/JVM. It contains no Android UI, network calls,
account state, purchases made on behalf of a user, or artwork approval claims.
The Android adapters provide verified receipts, local preferences, alpha masks,
and the actual list of installed content.

## Calendar and Year Book

`Catalogue.fromCsv` loads the canonical 366-row catalogue and rejects incomplete,
duplicate, malformed, or drifted mappings. The Northern fold number is always the
day index of a leap-year calendar. Southern dates come directly from the canonical
`south_date` column. No runtime six-month approximation is used. Both hemispheres
pin 1 January, 29 February, and 31 December.

`Fold.dateIn` explicitly checks whether 29 February exists. Java's ordinary
`MonthDay.atYear` would otherwise silently turn it into 28 February. Tests cover
2027–2030, 2100, and 2400 in both hemispheres.

`YearBook.pages` never supplies a Fold for a future date, including to an owner
or when a corrupt/future history entry exists. Free users can revisit opened
pages; missed past pages remain placeholders. Owners may open missed past dates.
A non-leap year retains one `AWAITING_LEAP_DAY` placeholder without borrowing
28 February's artwork. Catalogue draft field notes remain explicitly named
`draftFieldNote`; that field alone does not establish factual approval.

## Shuffle and permanence

Persist a `ShuffleState` **per Edition**, with all its fields. Each state has a
stable seed, calendar-year cycle, set of used fold numbers, and last selected date
and fold. Stable SplitMix64 plus Fisher–Yates gives a reproducible deck that does
not depend on the Kotlin runtime's Random implementation.

- Reopening, recomposition, and multiple minute draws on the same date reuse the
  same selection.
- Missed dates do not burn pages. Clock rollback consumes no new page.
- Installed updates add eligible subjects without clearing the used set.
- If all installed unused subjects are exhausted, hold the last page and report
  `WAITING_FOR_CONTENT`; never repeat a subject to hide the content gap.
- A fully exhausted 366-subject deck reports `EXHAUSTED`.
- A later calendar year creates a new cycle. Repetition in a later year is
  allowed by the user's instruction and keeps purchased Editions useful.
- Switching Editions must restore that Edition's saved state rather than create
  another deck. Persist the installation seed and never regenerate it at startup.

The `DailyPageSelector` keeps a free wallpaper pinned until a manual page turn,
automates owned Editions, and rolls an old owned Edition into Shuffle after its
calendar year. A future Edition is not available as an Almanac before its year.
A missing expected fold is reported separately from the actual retained active
fold, preventing a crane from being mislabeled as today's different species.
Commit the active page and shuffle state atomically after the adapter successfully
applies the new wallpaper. A failed apply must not burn a Shuffle page.

## Ownership

`EditionPurchase` contains the explicit product Edition, original purchase
instant, receipt state, and a recorded purchase-date timezone. An actual completed
purchase of Edition N during year N on or after 1 October grants N and N+1.
Buying an older Edition in a later year grants only the product purchased. Pending
and revoked purchases grant nothing.

UTC is the default date basis when no original timezone is available. The adapter
must use a consistent disclosed cutoff for store purchases and restores; it must
not repeatedly convert the same timestamp using a mutable current timezone.
If the app records an initial purchase timezone, retain it alongside the receipt.
A server-issued entitlement could settle cross-device local-date ambiguity, but
no server is assumed by this module.

`OwnershipSync.reconcile` replaces entitlement state only on a successful complete
purchase query. A successful empty snapshot revokes removed/refunded receipts and
their bonus Edition. An offline or failed query preserves cached ownership.
Purchase signature validation, acknowledgement, and authentic store restore are
responsibilities of the Play Billing adapter. A locally constructed domain object
is not proof of purchase.

## Depth and clock

The renderer supplies each individual digit's rasterized alpha with its real font
and placement. `DepthSolver` measures alpha coverage of each glyph, including
anti-aliased edges, against the placed subject alpha. It never substitutes an
average over all digits or an intersecting bounding rectangle.

If any glyph exceeds the occlusion budget, the solver nudges the clock upward in
8dp steps to the 8% safe top, then reduces scale in 5% steps to 60%, then draws the
clock in front. `BEHIND` also preserves this legibility safety. Explicit foreground placement also nudges/shrinks to fit the viewport. The foreground
fallback restores the requested composition if it fits the viewport. If no
rendered candidate fits, `fitsViewport=false` is returned; callers must not claim
a passing render. All requested dimensions and numeric preferences are validated
or normalized before graphics work.

`ClockFormatter` uses the requested locale's digits, supports a Latin-digit
override, 12/24-hour system or explicit choice, and localized date formats. The
Android adapter must separately respect the system's 12/24-hour preference.

## Scheduling

`CoreSchedule` computes future minute boundaries, local calendar midnight, and
chosen reminder times without assuming every day is 24 hours. DST gaps move to a
valid time; ambiguous reminder times choose the earlier occurrence and then the
following day. `ReminderLedger` records the date only after a notification posts
successfully and suppresses duplicate or backwards-clock sends.

These decisions do not make Android background scheduling exact. Doze, OEM
restrictions, reboot, permission changes, and battery use require adapter and real
device tests. The wallpaper should re-evaluate the current local date on every
visibility change rather than depending on a midnight wake while hidden.

## Verification

Run `./gradlew :core:test`. The suite covers the entire catalogue across both
hemispheres and leap/century years, future-art exclusion, persistent Shuffle,
October ownership boundaries, refunds/offline restore semantics, free/paid page
turns, missing content, per-glyph occlusion fallbacks, localized digits, and DST.
It does not replace the release gate of every approved fold × 1440 minute values
using actual bundled fonts and artwork, nor the physical device matrix.


## Android selection transactions

`OrihonRepository` now stages manual wallpaper changes in a durable pending record.
Opening Today proposes a page without consuming a Shuffle draw. A successful system
picker, static wallpaper apply, or non-preview live-engine frame commits active page,
Shuffle state, actual-date history, and any archive pin together. Cancellation discards
the proposal. Failed preference commits restore the previous in-memory snapshot and
report failure instead of claiming success.

The first Shuffle deck imports all lived Almanac subjects for the current calendar
year. If a page was opened today, switching modes keeps that day's page stable.
Actual history stores date → actual fold number for both modes. Calendar Year Book
access remains separate: a Shuffle draw does not pretend the calendar's different
subject was opened. A manually chosen, owned, past archive fold stays pinned through
the current local date; automatic rotation resumes on the next date.


Static exports stage with `forStatic=true`, so a home live engine cannot consume a
lock-only request while its bitmap is rendering. A confirmed lock-only static apply
records lived/opened history and clears the pending request without changing the
home live page, current-day Shuffle selection, or archive pin. HOME/BOTH applies
commit the selected page. Static images always omit the app clock.

`RepositoryTransactionTest` uses Android assets and isolated preferences to check
staging, cancellation, process recreation, presentation tokens, missing-art
rejection, write-failure rollback, free archive denial, and lock-only preservation.
These adapter tests simulate the apply confirmation; they do not claim a physical
OEM wallpaper picker was verified.

## December 2027 Prelude

The launch gift has exactly 31 global introductory pages, one per local date from
1–31 December 2027. Both hemispheres share the same Prelude. Hemisphere-specific
seasonal mapping starts on 1 January with Edition 2028. The initial mapping proposal
uses the canonical Northern December numbers 336–366, so labels still resolve to
the catalogue; it does not authorize reusing unapproved art.

Runtime reads `prelude-2027/manifest.json` from installed assets. It validates all
31 dates, unique fold numbers, catalogue identities, schema, year, and shared
hemisphere policy. It requires the manifest's approval and separately approved
Prelude artwork under `prelude-2027/NNN/`, with metadata edition 2027. It never
substitutes the Edition 2028 asset path. The present manifest is explicitly
unapproved, so absent content is reported as waiting for an update.

Prelude uses the free manual page turn and default depth clock. On 1 January a
free live wallpaper retains its last explicitly set Prelude fold, including its
Prelude asset path, until the user turns the page. Today's app view can offer
Edition 2028's crane separately. An owner of the current Edition can automatically
transition. Tests cover first/last dates, incomplete manifests, missing art,
future-page exclusion, and the free/paid year boundary.

The no-repeat promise applies to new Shuffle choices, including imported lived
Almanac subjects in the same calendar year. Choosing a past archive page or
returning to the fixed shared Almanac is an explicit revisit; changing the shared
calendar mapping to suppress such a revisit would break the almanac contract.
