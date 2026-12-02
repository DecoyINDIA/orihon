#!/usr/bin/env python3
"""Prepare the explicit, unapproved 31-day global December 2027 Prelude map."""
from pathlib import Path
import json

from build_content import write_json

ROOT = Path(__file__).resolve().parents[2]


def manifest(rows):
    december = sorted((r for r in rows if r["north_month_day"].startswith("12-")),
                      key=lambda r: r["north_month_day"])
    if len(december) != 31:
        raise ValueError("Canonical northern December must have 31 distinct dates")
    fields = ("fold_no", "fold_id", "name", "family", "field_note", "field_note_source")
    return {
        "schema_version": 1,
        "id": "prelude-2027",
        "year": 2027,
        "catalogue_edition": 2028,
        "hemisphere_policy": "shared",
        "release_approved": False,
        "notice": "Unapproved schedule only. No Prelude artwork is supplied or approved. "
                  "Both hemispheres share these 31 gift pages; seasonal mapping starts on 1 January 2028.",
        "folds": [dict(date="2027-" + row["north_month_day"],
                       **{field: row.get(field, "") for field in fields}) for row in december],
    }


def main():
    target = ROOT / "content/production/prelude-2027/manifest.json"
    if target.exists() and json.loads(target.read_text()).get("release_approved"):
        raise SystemExit("Refusing to overwrite an approved Prelude manifest; review changes explicitly.")
    rows = json.loads((ROOT / "content/catalogue.json").read_text())
    data = manifest(rows)
    write_json(target, data)
    print(f"Prepared {len(data['folds'])} unapproved global Prelude dates; no artwork generated.")


if __name__ == "__main__":
    main()
