"""Run with python -m unittest discover -s tools/content -p 'test_*.py'."""
import copy
from datetime import date
from pathlib import Path
import sys
import tempfile
import unittest

sys.path.insert(0, str(Path(__file__).resolve().parent))
from build_content import compile_content, write_json
from validate_content import load, required_folds, validate_catalogue, validate_fold, validate_release

ROOT = Path(__file__).resolve().parents[2]


class ContentTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.rows = load(ROOT / "content" / "catalogue.json")

    def test_canonical_catalogue_and_all_day_maps(self):
        self.assertEqual([], validate_catalogue(self.rows))

    def test_southern_hemisphere_changes_buffer(self):
        needed = required_folds(self.rows, date(2028, 1, 1), 90)
        self.assertEqual(90, len(needed["north"]))
        self.assertEqual(90, len(needed["south"]))
        self.assertGreater(len(needed["north"] | needed["south"]), 90)
        self.assertIn(189, needed["south"])
        self.assertNotIn(189, needed["north"])

    def test_century_leap_rules(self):
        for year, expected in ((2027, False), (2028, True), (2029, False), (2100, False), (2400, True)):
            needed = required_folds(self.rows, date(year, 1, 1), 90)
            for hemi in needed:
                self.assertEqual(expected, 60 in needed[hemi], (year, hemi))

    def test_reject_short_buffer(self):
        with self.assertRaises(ValueError):
            required_folds(self.rows, date(2028, 1, 1), 89)

    def test_duplicate_mapping_and_moved_anchor_rejected(self):
        changed = copy.deepcopy(self.rows)
        changed[0]["south_month_day"] = "01-02"
        errors = validate_catalogue(changed)
        self.assertTrue(any("permutation" in e for e in errors))
        self.assertTrue(any("01-01 must map" in e for e in errors))

    def test_unsourced_note_rejected(self):
        changed = copy.deepcopy(self.rows)
        changed[0]["field_note_source"] = ""
        self.assertTrue(any("primary source" in e for e in validate_catalogue(changed)))

    def test_no_ui_accent_in_art(self):
        changed = copy.deepcopy(self.rows)
        changed[0]["paper_accent"] = "shu"
        self.assertTrue(any("paper token" in e for e in validate_catalogue(changed)))

    def test_reference_layers_have_alpha_and_match_geometry(self):
        for num in (1, 35, 189):
            folder = ROOT / "content/reference/folds/2028" / f"{num:03}"
            self.assertEqual([], validate_fold(folder, self.rows[num-1], False))

    def test_reference_never_satisfies_production(self):
        errors = validate_fold(ROOT / "content/reference/folds/2028/001", self.rows[0], True)
        self.assertTrue(any("no production approval" in e for e in errors))
        self.assertTrue(any("rights have not" in e for e in errors))

    def test_gate_zero_candidates_are_complete_layers_but_not_approved(self):
        manifest_path = ROOT / "content/gate0/manifest.json"
        if not manifest_path.exists():
            self.skipTest("Optional Blender candidate package not generated")
        manifest = load(manifest_path)
        self.assertEqual(10, len(manifest["candidates"]))
        self.assertEqual([], manifest["approved"])
        self.assertFalse(manifest["gate0_passed"])
        for num in manifest["candidates"]:
            folder = ROOT / "content/gate0/folds/2028" / f"{num:03}"
            self.assertEqual([], validate_fold(folder, self.rows[num-1], False))
            self.assertTrue(validate_fold(folder, self.rows[num-1], True))

    def test_release_fails_closed_without_art_or_prelude(self):
        report = validate_release(ROOT / "content", date(2028, 1, 1))
        self.assertFalse(report["release_ready"])
        self.assertTrue(any("Gate 0" in e for e in report["errors"]))
        self.assertTrue(any("Prelude" in e for e in report["errors"]))

    def test_rollover_cannot_borrow_same_dates_from_old_edition(self):
        report = validate_release(ROOT / "content", date(2028, 12, 1))
        self.assertTrue(any("crosses/mismatches" in e for e in report["errors"]))

    def test_all_published_notes_are_sourced_and_short(self):
        self.assertTrue(all("field_note_draft" not in r for r in self.rows))
        notes = [r for r in self.rows if r.get("field_note")]
        self.assertGreaterEqual(len(notes), 5)
        self.assertEqual(len(load(ROOT / "content/editorial_notes.json")["notes"]), len(notes))
        self.assertTrue(all(len(r["field_note"]) < 120 for r in notes))
        self.assertTrue(all(r["field_note_source"].startswith("https://") for r in notes))


if __name__ == "__main__":
    unittest.main()
