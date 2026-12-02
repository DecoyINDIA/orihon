#!/usr/bin/env python3
"""Validate catalogue invariants and enforce fail-closed production content gates."""
from __future__ import annotations

import argparse
from collections import Counter
from datetime import date, datetime, timedelta
import hashlib
import json
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parents[2]
TOKENS = {"kozo", "washi", "kuro", "ai", "jade", "kraft", "gold", "sakura", "beni"}
ANCHORS = {"01-01": 1, "02-29": 60, "12-31": 366}
COUNTS = {"Bird": 100, "Animal": 110, "Insect": 66, "Flower": 90}


def load(path):
    return json.loads(Path(path).read_text(encoding="utf-8"))


def validate_catalogue(rows: list[dict]) -> list[str]:
    errors = []
    if len(rows) != 366:
        errors.append(f"Expected 366 rows; got {len(rows)}")
    if sorted(r["fold_no"] for r in rows) != list(range(1, 367)):
        errors.append("Fold numbers must be exactly 1–366")
    if len({r["name"].casefold() for r in rows}) != len(rows):
        errors.append("Duplicate subject names")
    if Counter(r["family"] for r in rows) != COUNTS:
        errors.append("Incorrect family distribution")
    for hemi in ("north", "south"):
        key = f"{hemi}_month_day"
        values = [r[key] for r in rows]
        calendar_days = {(date(2000, 1, 1) + timedelta(days=n)).strftime("%m-%d") for n in range(366)}
        if set(values) != calendar_days or len(values) != len(set(values)):
            errors.append(f"{hemi}: date mapping is not a leap-year permutation")
        mapping = {r[key]: r["fold_no"] for r in rows}
        for day, num in ANCHORS.items():
            if mapping.get(day) != num:
                errors.append(f"{hemi}: {day} must map to No. {num:03}")
        ordered = sorted(rows, key=lambda r: r[key])
        for i in range(2, len(ordered)):
            if len({r["family"] for r in ordered[i-2:i+1]}) == 1:
                errors.append(f"{hemi}: family run longer than two at {ordered[i][key]}")
    for row in rows:
        num = row["fold_no"]
        expected = (date(2000, 1, 1) + timedelta(days=num-1)).strftime("%m-%d")
        if row["north_month_day"] != expected or row["fold_id"] != f"No. {num:03}":
            errors.append(f"No. {num:03}: date-index or catalogue-label mismatch")
        paper = [row["paper_primary"], row.get("paper_accent", "")]
        if not paper[0] or any(p and p not in TOKENS for p in paper):
            errors.append(f"No. {num:03}: invalid paper token")
        if row["family"] == "Flower":
            if int(row["north_month_day"][:2]) != int(row["peak_bloom_month_north"]):
                errors.append(f"No. {num:03}: flower is outside declared bloom month")
        if row.get("field_note"):
            if len(row["field_note"]) >= 120:
                errors.append(f"No. {num:03}: note must be under 120 characters")
            if not row.get("field_note_source", "").startswith("https://"):
                errors.append(f"No. {num:03}: note has no recorded HTTPS primary source")
            if row.get("editorial_status") != "source_checked":
                errors.append(f"No. {num:03}: note is not source checked")
    return errors


def validate_fold(folder: Path, row: dict, production: bool) -> list[str]:
    errors = []
    label = row["fold_id"]
    if not (folder / "meta.json").is_file():
        return [f"{label}: missing metadata ({folder})"]
    meta = load(folder / "meta.json")
    for field, expected in (("id", row["fold_no"]), ("name", row["name"]), ("family", row["family"])):
        if meta.get(field) != expected:
            errors.append(f"{label}: metadata {field} disagrees with catalogue")
    if not meta.get("field_note") or not meta.get("field_note_source", "").startswith("https://"):
        errors.append(f"{label}: missing sourced field note")
    if len(meta.get("field_note", "")) >= 120:
        errors.append(f"{label}: field note must be under 120 characters")
    for key in ("field_note", "field_note_source"):
        if key in row and meta.get(key) != row[key]:
            errors.append(f"{label}: metadata {key} disagrees with editorial ledger")
    expected_papers = [p for p in (row.get("paper_primary"), row.get("paper_accent")) if p]
    if expected_papers and meta.get("paper") != expected_papers:
        errors.append(f"{label}: paper materials disagree with catalogue")
    for placement in ("clock", "quiet"):
        anchor = meta.get("anchor", {}).get(placement, {})
        if not all(isinstance(anchor.get(k), (float, int)) for k in ("x", "y", "scale")):
            errors.append(f"{label}: missing {placement} normalized anchor")
            continue
        if not (0 <= anchor["x"] <= 1 and 0 <= anchor["y"] <= 1 and .55 <= anchor["scale"] <= 1):
            errors.append(f"{label}: {placement} anchor is outside its safe range")
        if placement == "quiet" and anchor["y"] < .3:
            errors.append(f"{label}: quiet anchor must preserve the top 30%")
    if not meta.get("provenance") or not meta.get("designer"):
        errors.append(f"{label}: missing provenance/designer")
    if production:
        if meta.get("art_status") != "approved" or meta.get("release_approved") is not True:
            errors.append(f"{label}: artwork has no production approval")
        approval = meta.get("approval", {})
        if not approval.get("reviewer") or not approval.get("reviewed_on"):
            errors.append(f"{label}: missing named/date-stamped art approval")
        if meta.get("provenance", {}).get("rights_status") != "cleared":
            errors.append(f"{label}: rights have not been cleared")
        if meta.get("editorial_status") != "source_checked":
            errors.append(f"{label}: field note has not been source checked")
    alpha_shapes = []
    for variant in ("light", "dark"):
        path = folder / f"subject_{variant}.webp"
        if not path.is_file():
            errors.append(f"{label}: missing {variant} subject")
            continue
        try:
            with Image.open(path) as image:
                if image.height != 1440 or "A" not in image.getbands():
                    errors.append(f"{label}: {variant} must be 1440px high with alpha")
                rgba = image.convert("RGBA")
                alpha = rgba.getchannel("A")
                if not alpha.getbbox() or alpha.getextrema()[0] != 0:
                    errors.append(f"{label}: {variant} must contain subject and transparent background")
                alpha_shapes.append((image.size, alpha.tobytes()))
            declared = meta.get("variants", {}).get(variant, {}).get("sha256")
            if declared and declared != hashlib.sha256(path.read_bytes()).hexdigest():
                errors.append(f"{label}: {variant} asset checksum mismatch")
        except (OSError, ValueError) as exc:
            errors.append(f"{label}: unreadable {variant}: {exc}")
    if len(alpha_shapes) == 2 and alpha_shapes[0] != alpha_shapes[1]:
        errors.append(f"{label}: light/dark geometry differs")
    return errors


def required_folds(rows: list[dict], start: date, days: int) -> dict[str, set[int]]:
    if days < 90:
        raise ValueError("Production requires a minimum of 90 future days")
    maps = {hemi: {r[f"{hemi}_month_day"]: r["fold_no"] for r in rows} for hemi in ("north", "south")}
    result = {"north": set(), "south": set()}
    for n in range(days):
        day = (start + timedelta(days=n)).strftime("%m-%d")
        for hemi in maps:
            result[hemi].add(maps[hemi][day])
    return result


def validate_release(content: Path, start: date, days: int = 90, require_prelude: bool = True) -> dict:
    rows = load(content / "catalogue.json")
    errors = validate_catalogue(rows)
    required = required_folds(rows, start, days)
    # An Edition covers one calendar year. Never satisfy a rollover with the old
    # Edition's catalogue, even when the month/day happens to be identical.
    edition = rows[0]["edition"]
    if start.year != edition or (start + timedelta(days=days-1)).year != edition:
        errors.append("Buffer crosses/mismatches an Edition; validate and bundle the next Edition separately")
    both = sorted(required["north"] | required["south"])
    by_id = {r["fold_no"]: r for r in rows}
    for num in both:
        errors.extend(validate_fold(content / "production" / "folds" / str(edition) / f"{num:03}", by_id[num], True))
    gate0 = load(content / "gate0" / "manifest.json") if (content / "gate0" / "manifest.json").exists() else {}
    approvals = gate0.get("approved", [])
    if len(set(approvals)) < 10:
        errors.append("Gate 0 needs ten distinct approved folds; candidates are not approvals")
    for num in set(approvals):
        if num not in by_id:
            errors.append(f"Gate 0 approval references unknown fold {num}")
        else:
            errors.extend(validate_fold(content / "gate0" / "folds" / str(edition) / f"{num:03}", by_id[num], True))
    if require_prelude:
        prelude = content / "production" / "prelude-2027" / "manifest.json"
        if not prelude.exists():
            errors.append("December Prelude: no approved 31-day manifest")
        else:
            data = load(prelude)
            records = data.get("folds", [])
            if sorted(r.get("date", "") for r in records) != [f"2027-12-{n:02}" for n in range(1, 32)]:
                errors.append("December Prelude: all 31 date approvals are required")
            if len({r.get("fold_no") for r in records}) != 31 or len({r.get("name") for r in records}) != 31:
                errors.append("December Prelude: 31 distinct folds are required")
            for row in records:
                if not all(k in row for k in ("fold_no", "fold_id", "name", "family")):
                    errors.append("December Prelude: malformed fold entry")
                    continue
                errors.extend(validate_fold(prelude.parent / f"{row['fold_no']:03}", row, True))
    return {"release_ready": not errors, "edition": edition, "from": start.isoformat(), "days": days,
            "required_north": sorted(required["north"]), "required_south": sorted(required["south"]),
            "required_unique_folds": len(both), "errors": errors}


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--content", type=Path, default=ROOT / "content")
    parser.add_argument("--release", action="store_true")
    parser.add_argument("--from-date", type=date.fromisoformat, default=date(2028, 1, 1))
    parser.add_argument("--days", type=int, default=90)
    parser.add_argument("--report", type=Path)
    args = parser.parse_args()
    if args.release:
        report = validate_release(args.content, args.from_date, args.days)
    else:
        rows = load(args.content / "catalogue.json")
        errors = validate_catalogue(rows)
        by_id = {r["fold_no"]: r for r in rows}
        for num in load(args.content / "manifest.json")["reference_fold_numbers"]:
            errors.extend(validate_fold(args.content / "reference" / "folds" / "2028" / f"{num:03}", by_id[num], False))
        report = {"reference_valid": not errors, "release_ready": False, "errors": errors,
                  "note": "Passing reference validation does not authorize production release."}
    if args.report:
        args.report.parent.mkdir(parents=True, exist_ok=True)
        args.report.write_text(json.dumps(report, indent=2) + "\n")
    display = dict(report)
    if len(report["errors"]) > 12:
        display["errors"] = report["errors"][:12]
        display["additional_errors"] = len(report["errors"]) - 12
    print(json.dumps(display, indent=2))
    raise SystemExit(bool(report["errors"]))


if __name__ == "__main__":
    main()
