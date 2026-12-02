# Localization handoff

The build currently presents English UI. It supports RTL layout and locale-aware
clock/date formatting in the core, but that is not a claim of a fully translated
app. The mandated launch languages are English, Hindi, Spanish, Brazilian
Portuguese, German, French, Japanese and Indonesian. Native review remains a
release requirement, especially for species names and field notes.

## Prepared materials

- `tools/i18n/ui_resource_proposal.json` records 155 static resources and the
  current source-file hashes. Translatable literals in `ui/**` have been migrated
  to resource lookups. The 16 interpolated UI sentences have also been migrated;
  the current proposal has zero outstanding dynamic migrations.
- `tools/i18n/dynamic_resources.json` owns 20 manually authored strings
  and two plural resources. These include the Edition year, price, slider values,
  onboarding progress, family labels and opened-page count.
- `app/src/main/res/values/strings_ui.xml` contains generated English resources.
  Seven brand/font names are marked non-translatable.
- `tools/i18n/drafts/{locale}.json` contains a translation ledger for each of the
  seven additional locales. Each has 170 translation entries, including individual
  plural forms: all 170 are complete machine-authored drafts, with no missing
  translations. None is marked native-reviewed.
- `tools/i18n/seed_drafts.json` stores the small draft glossary. It is a starting
  point for an editor, not a language-quality endorsement.

No draft language file is included in Android's locale resource directories.
Do not add languages to a device language picker merely because a draft exists.
The extractor alone does not change Kotlin. The checked migration was applied
with `apply_static.py`, followed by manual positional/plural changes. Platform,
billing and share-card messages need a separate resource pass before shipping
additional languages; the UI ledger is not a claim of complete app localization.

## Refresh the proposal

```sh
python tools/i18n/extract_ui.py --write-base
python tools/i18n/apply_static.py
python tools/i18n/validate.py
python -m unittest discover -s tools/i18n -p 'test_*.py'
```

The extractor skips comments, distinguishes nested interpolation from a plain
string, preserves Unicode, escapes Android apostrophes and XML, and never modifies
Kotlin files. Re-running it preserves previous translations whose source text is
unchanged. It also keeps generated resource keys already referenced by the UI.
Do not treat its text classification as an Android compiler or a semantic AST.
Review the proposal before applying replacements. `apply_static.py` is a dry run
unless `--apply` is given. It validates every source hash and literal span before
editing any file, supports only a single top-level composable per file, and
rejects stale source snapshots instead of guessing at positions.

The migrated screens capture `LocalContext.current.resources` at composable
entry and use `uiResources.getString(...)` in rendering and callbacks. This keeps
resource lookups valid inside click handlers and coroutines. `stringResource`
is also suitable within a composable expression, but not inside a plain callback.
Use `context.getString(...)` for non-Compose platform classes.
Give dynamic text explicit positional arguments, such as `%1$d`, and use plurals
for counts where required. Keep manually authored dynamic resources or plurals
in `dynamic_resources.json`; the generator includes them without inferring their
argument semantics. The ledger validator rejects changed positional placeholders.

## Native review and packaging

An editor reviews each translation against the quiet, factual brand voice, tests
the actual screen and records `status: reviewed`, `native_reviewer` and
`reviewed_on`. A translation must not be marked reviewed because a model produced
it. Preserve Orihon and font names; translate the surrounding UI. Review
"Year Book", "fold", "Edition" and "The Year" as product terminology, not a series
of unrelated dictionary substitutions.

Species names and notes have a separate catalogue review. Keep the original fact
source attached to each translated note; translation is not a new source. Check
that the translated note stays short without adding a stronger claim. Record the
native editor for the shipped content window in the same release evidence.

After review, create Android locale resource directories (for example,
`values-hi`, `values-es`, `values-b+pt+BR`, `values-de`, `values-fr`, `values-ja` and
`values-b+id`). Generate an Android locale configuration only for languages that
are actually packaged and reviewed. Always retain English as the fallback.

```sh
python tools/i18n/validate.py --release
```

This gate currently fails because the translations and catalogue language review
are unfinished. Passing the non-release ledger validator only means its structure
is consistent. It does not approve language quality or certify that strings
outside the migrated UI directory have been translated.

## Device review

Check all four main screens, onboarding, paywall, permissions, errors and sharing.
Test at 200% font size, narrow portrait, landscape, and RTL pseudo-locales. Names
must wrap without hiding actions. Clock numerals should follow the selected locale
unless Latin numerals are requested. Check 12-hour period labels and date lengths.
Verify that TalkBack reads the fold name and sourced field note once, in the
correct order. Re-capture store screenshots separately for each advertised
language after the UI and artwork pass their release gates.
