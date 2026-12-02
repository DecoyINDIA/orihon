# Discovery plan for Google Play

Prepared 2 December 2026. This is a plan, not a result. Orihon has no live listing, so no search rank, keyword volume, conversion rate or install figure has been measured. Nothing here promises a position in search. Check every claim against the [evidence checklist](evidence.md) before submission.

## What Google Play actually ranks on

Google says Play search weighs relevance, metadata, quality, availability and context. [Discovery and ranking](https://support.google.com/googleplay/android-developer/answer/9958766). In practice that splits into two jobs.

1. **Be understood.** The title, short description and full description are the only text Orihon controls. They need to say plainly what the app is, in the words people type: origami wallpaper, paper art, folded paper, home screen wallpaper.
2. **Be chosen.** Once Orihon shows up, people have to tap, install, keep it and rate it. Listing conversion, ratings, uninstalls and Android vitals are quality signals copy cannot fake. Better words help Orihon get seen. Only a good listing page and a stable app keep it there.

Repeating keywords or listing them is against the [metadata policy](https://support.google.com/googleplay/android-developer/answer/9898842) and reads badly. Each phrase below appears where a person would naturally say it.

## Where Orihon can realistically win

The [search sample](research.md#observed-search-results) from 2 December 2026 shows that "origami wallpaper" returns mostly folding guides and an icon pack, plus one wallpaper maker. Few results there are finished origami wallpapers. That gap is the best opening. "Daily wallpaper" and broad "wallpaper" are crowded with large libraries and Google's own app. A new paid app with no reviews is unlikely to place there early, so do not aim the copy at them.

| Priority | Phrase | Where it lives | Why |
| --- | --- | --- | --- |
| 1 | origami wallpaper(s) | Title, short description, full description | Exact match to the product, thin finished-art competition in the sample |
| 2 | paper art wallpaper, folded paper | Short and full description | Observed results were paintings and fluid art. Folded paper is a distinct angle |
| 3 | minimalist wallpaper, home screen wallpaper | Full description | Describes the look and placement truthfully. Broad and competitive, so supporting only |
| Later | daily wallpaper, live wallpaper, clock wallpaper, dark mode wallpaper | Gated paragraphs below | Only once each feature passes its release evidence |

These priorities are a hypothesis from one public sample. Replace them with Play Console search-term rows once real impressions exist.

## Launch copy (now in `en-IN/`)

| Field | Text | Count |
| --- | --- | --- |
| Title | Orihon: Origami Wallpapers | 26 / 30 |
| Short description | Origami paper art wallpapers for anyone who stops to look at the light on a fold | 80 / 80 |
| Full description | [full-description.txt](en-IN/full-description.txt) | 1,163 / 4,000 |

**Title kept.** It already carries the strongest phrase. "Orihon: Origami Art Wallpaper" (29) is a fallback if the plural reads oddly in Console preview.

**Short description rewritten.** The old line had neither "wallpaper" nor "paper art". The new one names the product in its first four words, then speaks to the person who looks closely. A shorter backup is "Origami wallpapers for people who stop to look at the light on a fold" (69).

**Full description expanded** from 276 to 1,163 characters. It speaks to people who draw, paint, photograph and design. It uses "origami" three times, "wallpaper" five times and each supporting phrase once. It makes no claim about daily rotation, the clock, offline use, privacy, ads or battery, because none of those has release evidence yet.

The copy has no em dashes, no superlatives, no rankings and no invented reviews.

## Paragraphs to add as evidence lands

Each block below is ready to paste once its row in the [evidence checklist](evidence.md#future-copy-and-its-proof) is signed off on the final build. Each one also adds a search phrase that is currently off limits. Add them one at a time and note the date in the weekly record, so any change in traffic can be traced.

**Daily rotation** (adds "daily wallpaper", "new wallpaper every day")

> A NEW FOLD EVERY DAY
>
> Orihon works like a page-a-day almanac. Each morning there is a new folded shape waiting: a crane on New Year's Day, a fox in November, a lotus in July. Everyone in the same hemisphere opens the same page on the same date.

**Live clock** (adds "live wallpaper", "clock wallpaper")

> THE TIME, BEHIND THE PAPER
>
> Orihon can also run as a live wallpaper with a clock set behind the paper. The fold overlaps the numbers and casts a soft shadow across them, the way a sheet would if you laid it on a page of print.

**Light and dark** (adds "dark wallpaper", "dark mode")

> PAPER BY DAY, INK BY NIGHT
>
> Every fold comes in a light version and a dark one. Keep the one you like or let it follow your phone's theme.

**Year Book and sharing**

> KEEP THE PAGES YOU OPENED
>
> The Year Book holds every fold you've opened. Share one you liked, or a week of them. Pages you haven't reached yet stay folded.

**Privacy and purchase** (after the dependency, Data safety and paid-download checks)

> Buy Orihon once. No ads, no subscription, no account. Your settings stay on your phone.

## Beyond the words

These matter as much as the copy, and some matter more.

1. **First two screenshots.** Most people decide from the images. Lead with an origami wallpaper on a real home screen, then the preview. The [shot list](screenshots.md) already covers this. Put "origami wallpaper" in the alt text where Console offers it.
2. **Category and tags.** Personalization, with Wallpaper and, once verified, Live wallpaper. Tags help Play understand what Orihon is.
3. **Ratings.** Ratings are what people see next to the name, and they feed Play's view of quality. Consider Google Play's in-app review prompt, shown once after someone has used a wallpaper for a few days. It needs no new permission, but it is a new Google library. Check its data handling against the Data safety form and the no-analytics rule before adding it, and record the decision in the release gates.
4. **Stability.** Watch crash, ANR, wake lock and battery vitals from day one. Google says apps over its bad-behaviour thresholds can lose visibility. Thresholds are in the [measurement plan](research.md#launch-measurement).
5. **Localization.** Each translated listing is its own set of searchable text. Follow the [localization order](research.md#localization-order): Hindi, then Japanese, where origami vocabulary is native. Have a native speaker write the copy rather than translate it word for word, and check real search phrases for each language.
6. **A plain web page.** People ask AI assistants and Google for "origami wallpaper apps". A short public page that says what Orihon is in its first sentence, shows real screenshots, answers a few common questions and links to the Play listing gives those systems something accurate to quote. Mark it up as a `SoftwareApplication`, keep its claims inside the same evidence limits and include the quiet "powered by solver" credit.

## How to know it is working

Use the existing [measurement plan](research.md#launch-measurement). In short, after launch, check weekly:

- Search-term rows in Listing conversion analysis. Are "origami wallpaper" and related terms appearing, and in which countries?
- Store listing visitors and conversion rate, by traffic source.
- Ratings count and average.
- Android vitals.

Change one thing at a time. Give each change at least 14 days. Run [the first experiment](research.md#first-experiment) only once baseline traffic exists.

powered by solver
