import json
import tempfile
import unittest
from pathlib import Path
import numpy as np
from PIL import Image
import cutout_studies as cut


class CutoutTests(unittest.TestCase):
    def test_normalization_and_dark_alpha(self):
        subject = Image.new('RGBA', (30, 20))
        subject.paste((80, 120, 160, 255), (4, 3, 25, 17))
        image, scale = cut.normalize(subject)
        self.assertEqual(image.size, (1440, 1440))
        self.assertGreater(scale, 0)
        self.assertGreater(image.getchannel('A').getbbox()[0], 0)
        channels = image.split()
        dark = Image.merge('RGBA', tuple(c.point(lambda v: round(v * .86)) for c in channels[:3]) + (channels[3],))
        self.assertEqual(image.getchannel('A').tobytes(), dark.getchannel('A').tobytes())

    def test_check_detects_corrupt_hash_and_alpha(self):
        with tempfile.TemporaryDirectory() as temp:
            folder = Path(temp)
            im = Image.new('RGBA', (1440, 1440))
            im.paste((60, 70, 80, 255), (200, 500, 1200, 800))
            variants = {}
            for theme in ('light', 'dark'):
                path = folder / f'subject_{theme}.webp'
                im.save(path, 'WEBP', lossless=True, exact=True)
                variants[theme] = {'sha256': cut.digest(path)}
            (folder / 'meta.json').write_text(json.dumps({'variants': variants}))
            self.assertEqual(cut.check(folder), [])
            variants['dark']['sha256'] = 'wrong'
            (folder / 'meta.json').write_text(json.dumps({'variants': variants}))
            self.assertTrue(any('checksum' in e for e in cut.check(folder)))
            im.putpixel((0, 0), (1, 1, 1, 255))
            im.save(folder / 'subject_dark.webp', 'WEBP', lossless=True, exact=True)
            self.assertTrue(any('alpha differs' in e for e in cut.check(folder)))

    def test_rejects_too_narrow_fill(self):
        with tempfile.TemporaryDirectory() as temp:
            folder = Path(temp)
            im = Image.new('RGBA', (1440, 1440))
            im.paste((60, 70, 80, 255), (500, 500, 800, 800))
            variants = {}
            for theme in ('light', 'dark'):
                path = folder / f'subject_{theme}.webp'
                im.save(path, 'WEBP', lossless=True, exact=True)
                variants[theme] = {'sha256': cut.digest(path)}
            (folder / 'meta.json').write_text(json.dumps({'variants': variants, 'family': 'Bird'}))
            self.assertTrue(any('fill width' in e for e in cut.check(folder)))

    def test_repeat_encoding_is_byte_identical(self):
        image = Image.new('RGBA', (100, 100), (37, 72, 123, 128))
        with tempfile.TemporaryDirectory() as temp:
            a, b = Path(temp) / 'a.webp', Path(temp) / 'b.webp'
            for path in (a, b):
                image.save(path, 'WEBP', lossless=True, method=6, exact=True)
            self.assertEqual(a.read_bytes(), b.read_bytes())

    def test_pipeline_repeat(self):
        class Session:
            def run(self, *_args):
                result = np.full((1, 1, 1024, 1024), -20, dtype=np.float32)
                result[:, :, 300:800, 100:900] = 20
                return [result]
        with tempfile.TemporaryDirectory() as temp:
            out = Path(temp)
            self.assertEqual(cut.run(1, Session(), out), [])
            folder = out / '001'
            first = {p.name: p.read_bytes() for p in folder.iterdir()}
            self.assertEqual(cut.run(1, Session(), out), [])
            self.assertEqual(first, {p.name: p.read_bytes() for p in folder.iterdir()})
            meta = json.loads(first['meta.json'])
            self.assertNotIn('approval', meta)
            self.assertNotIn('rights_status', meta['provenance'])

if __name__ == '__main__':
    unittest.main()
