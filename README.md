# orihon

**A year, folded.**

A native Android page-a-day origami almanac, with a live clock behind the paper.
Kotlin · Jetpack Compose · offline first · no account · no advertising.

## Current status

Implementation in progress from the attached, canonical [product handoff](CODEX_HANDOFF.md).
This repository started empty on 2 December 2026. Design images under `design/reference/`
are supplied composition studies, **not approved final artwork or real app screenshots**.
The original review remains in [REVIEW_LOG.md](REVIEW_LOG.md).

See [implementation progress](docs/IMPLEMENTATION.md) and [release gates](docs/RELEASE_GATES.md).

## Editions

Edition 2028 maps 366 unique folds to dates, separately for each hemisphere.
Today's fold and the default depth clock are free. The Year is a one-time Edition
purchase for automatic page turns, clock controls, archive, and Shuffle.

## Repository

- `catalogue/`: canonical date and species catalogue supplied with the brief.
- `design/reference/`: original artwork studies and generators, preserved for traceability.
- `core/`: deterministic calendar, entitlement, shuffle, and clock rules.
- `app/`: native Android UI, live wallpaper, local state, reminders, and Play Billing.
- `content/`: asset metadata, sourced notes, and explicitly staged art.
- `tools/`: content validation and production support.

Powered by solver.
