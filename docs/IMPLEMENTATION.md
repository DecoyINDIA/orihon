# Implementation ledger

Repository: https://github.com/DecoyINDIA/orihon · branch: `main`.
Each completed task is validated, committed, and pushed separately. All work is
traceable to CODEX_HANDOFF.md v1.3. Unverified external requirements remain open.

| Task | Scope | Status |
|---|---|---|
| 01 | Import canonical brief, catalogue, reference art, and task/release ledger | Complete |
| 02 | Reproducible Android/Gradle project and CI | In progress |
| 03 | Calendar, leap years, hemispheres, entitlement, shuffle domain rules | In progress |
| 04 | Content extraction, provenance, factual sources, validation, Gate 0 candidates | In progress |
| 05 | Local app state and offline repository | Planned |
| 06 | Today, onboarding, Year Book, Clock, Settings and purchase UI | Planned |
| 07 | Live depth-clock wallpaper, static apply and device capability handling | Planned |
| 08 | Purchase/restore, reminders, date/time/reboot handling | Planned |
| 09 | Fold, weekly, and yearly share cards | Planned |
| 10 | Accessibility, localization infrastructure, privacy and release materials | Planned |
| 11 | Build, automated checks, independent code review and fixes | Planned |
| 12 | Final release readiness report and device-test handoff | Planned |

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
