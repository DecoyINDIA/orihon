import sys
from pathlib import Path
import unittest
import xml.etree.ElementTree as ET

sys.path.insert(0,str(Path(__file__).resolve().parent))
from extract_ui import literals, decode_kotlin, android_text, key_for
from validate import validate


class I18nTests(unittest.TestCase):
    def test_comments_and_nested_interpolation_are_not_spurious_labels(self):
        source='// "ignore"\nText("Clock") /* outer "x" /* inner */ done */\nText("Time ${f(\"HH:mm\")}")'
        self.assertEqual(["Clock",'Time ${f("HH:mm")}'],[s[2] for s in literals(source)])

    def test_unicode_and_android_escaping_are_preserved(self):
        text=decode_kotlin('Today’s fold\\nA & B')
        self.assertEqual("Today’s fold\nA & B",text)
        encoded=android_text("Today's \"paper\" & ink")
        node=ET.fromstring(f"<string>{encoded}</string>")
        self.assertEqual("Today\\'s \\\"paper\\\" & ink",node.text)

    def test_keys_stable_and_text_changes_get_new_keys(self):
        self.assertEqual(key_for("Today"),key_for("Today"))
        self.assertNotEqual(key_for("Today"),key_for("Today."))

    def test_drafts_are_valid_but_cannot_pass_release(self):
        self.assertTrue(validate(False)["valid"])
        self.assertFalse(validate(True)["release_ready"])


if __name__=="__main__":unittest.main()
