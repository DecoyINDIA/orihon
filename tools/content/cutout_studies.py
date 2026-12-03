"""Offline BiRefNet cutouts. Outputs remain unreviewed candidates."""
import argparse
import hashlib
import json
from pathlib import Path
import sys

import numpy as np
from PIL import Image, ImageDraw, ImageFilter, ImageFont

ROOT = Path(__file__).resolve().parents[2]
REVISION = '534d3c82d3bb8b2f0867db6dfbc3a525b8e42f67'
WEIGHTS_SHA256 = '58f621f00f5d756097615970a88a791584600dcf7c45b18a0a6267535a1ebd3c'
MODEL = {'name': 'onnx-community/BiRefNet-ONNX', 'revision': REVISION,
         'weights_sha256': WEIGHTS_SHA256, 'licence_text': 'license: mit',
         'licence_source': f'https://huggingface.co/onnx-community/BiRefNet-ONNX/blob/{REVISION}/README.md'}
PILOT = (1, 3, 4, 5, 16, 19, 29, 61, 76, 90)


def digest(path):
    h = hashlib.sha256()
    with path.open('rb') as f:
        for chunk in iter(lambda: f.read(1024 * 1024), b''):
            h.update(chunk)
    return h.hexdigest()


def cutout(image, mask):
    """Suppress low-confidence backdrop and unmix beige at fractional edges.

    The segmentation threshold is a heuristic; fine parts and residual shadows
    still require visual review, and cannot be certified by this operation.
    """
    rgb = np.asarray(image.convert('RGB'), dtype=np.float32)
    m = np.asarray(mask, dtype=np.float32) / 255
    # Discard low-confidence background/shadow rather than interpreting it as paper.
    alpha = np.clip((m - .5) * 2, 0, 1)
    border = np.concatenate((rgb[0], rgb[-1], rgb[:, 0], rgb[:, -1]))
    background = np.median(border, axis=0)
    # Invert the standard foreground/background blend on antialiased pixels.
    safe = np.maximum(alpha[..., None], 1 / 255)
    foreground = np.clip((rgb - (1 - alpha[..., None]) * background) / safe, 0, 255)
    rgba = np.dstack((np.rint(foreground).astype('uint8'), np.rint(alpha * 255).astype('uint8')))
    rgba[rgba[:, :, 3] == 0, :3] = 0
    return Image.fromarray(rgba, 'RGBA')


def normalize(image):
    box = image.getchannel('A').getbbox()
    if box is None:
        raise ValueError('empty mask')
    cropped = image.crop(box)
    scale = 1354 / max(cropped.size)
    size = tuple(max(1, round(v * scale)) for v in cropped.size)
    cropped = cropped.resize(size, Image.Resampling.LANCZOS)
    canvas = Image.new('RGBA', (1440, 1440))
    canvas.paste(cropped, ((1440 - size[0]) // 2, (1440 - size[1]) // 2))
    return canvas, scale


def check(folder):
    meta = json.loads((folder / 'meta.json').read_text(encoding='utf-8'))
    images = []
    errors = []
    for theme in ('light', 'dark'):
        path = folder / f'subject_{theme}.webp'
        with Image.open(path) as im:
            im.load()
            if im.format != 'WEBP' or im.size != (1440, 1440) or im.mode != 'RGBA':
                errors.append(f'{theme}: invalid dimensions or RGBA format')
            images.append(im.convert('RGBA'))
        if path.read_bytes()[12:16] != b'VP8L':
            errors.append(f'{theme}: not lossless WebP')
        if meta['variants'][theme]['sha256'] != digest(path):
            errors.append(f'{theme}: checksum mismatch')
    a, b = (im.getchannel('A') for im in images)
    if a.tobytes() != b.tobytes():
        errors.append('alpha differs')
    box = a.getbbox()
    if not box or a.getextrema()[0] != 0:
        errors.append('missing subject or transparency')
    elif box[0] == 0 or box[1] == 0 or box[2] == 1440 or box[3] == 1440:
        errors.append('alpha touches canvas edge')
    if box:
        width = (box[2] - box[0]) / 1440
        if width < .55 or width > .90:
            errors.append(f'fill width {width:.1%} outside 55–90%; flower leaf/pad exceptions require review')
    return errors


def run(num, session, output):
    manifest = json.loads((ROOT / 'assets/wallpapers/manifest.json').read_text(encoding='utf-8'))
    item = next(x for x in manifest['items'] if x['id'] == num)
    source = ROOT / 'assets/wallpapers/originals/light' / item['filename']
    if digest(source) != item['variants']['light']['sha256']:
        raise ValueError(f'{source}: source checksum mismatch')
    row = next(x for x in json.loads((ROOT / 'content/catalogue.json').read_text(encoding='utf-8')) if x['fold_no'] == num)
    image = Image.open(source).convert('RGB')
    sample = image.resize((1024, 1024), Image.Resampling.LANCZOS)
    x = np.asarray(sample, dtype=np.float32) / 255
    x = (x - np.array([.485, .456, .406], dtype=np.float32)) / np.array([.229, .224, .225], dtype=np.float32)
    logits = session.run(None, {'input_image': x.transpose(2, 0, 1)[None]})[0][0, 0]
    probabilities = 255 / (1 + np.exp(-np.clip(logits, -30, 30)))
    mask = Image.fromarray(probabilities.astype('uint8')).resize(image.size, Image.Resampling.LANCZOS)
    light, scale = normalize(cutout(image, mask))
    channels = light.split()
    dark = Image.merge('RGBA', tuple(c.point(lambda v: round(v * .86)) for c in channels[:3]) + (channels[3],))
    folder = output / f'{num:03}'
    if folder.exists() and not (folder / 'meta.json').exists() and any(folder.iterdir()):
        raise ValueError(f'{folder}: refusing to overwrite unrecognized content')
    if (folder / 'meta.json').exists():
        existing = json.loads((folder / 'meta.json').read_text(encoding='utf-8'))
        if existing.get('art_status') != 'candidate' or existing.get('release_approved') is not False or existing.get('approval') or existing.get('provenance', {}).get('rights_status'):
            raise ValueError(f'{folder}: refusing to overwrite reviewed content')
    folder.mkdir(parents=True, exist_ok=True)
    variants = {}
    for theme, im in (('light', light), ('dark', dark)):
        path = folder / f'subject_{theme}.webp'
        im.save(path, 'WEBP', lossless=True, method=6, exact=True)
        variants[theme] = {'sha256': digest(path), 'bytes': path.stat().st_size, 'size': list(im.size)}
    bbox = light.getchannel('A').getbbox()
    meta = {'schema_version': 1, 'id': num, 'fold_id': row['fold_id'], 'edition': 2028,
            'name': row['name'], 'family': row['family'], 'pose': row['pose'],
            'paper': [v for v in (row['paper_primary'], row['paper_accent']) if v],
            'field_note': row['field_note'], 'field_note_source': row['field_note_source'],
            'editorial_status': row['editorial_status'],
            'anchor': {'clock': {'x': .5, 'y': .36, 'scale': .88}, 'quiet': {'x': .5, 'y': .42, 'scale': .88}},
            'occlusion_mask_bbox': [round(v / 1440, 6) for v in bbox],
            'canvas_normalization': {'scale': scale, 'fit': '94% square, Lanczos'},
            'provenance': {'kind': 'ai_study_cutout', 'source': source.relative_to(ROOT).as_posix(),
                           'source_sha256': digest(source), 'cutout_model': MODEL,
                           'description': 'AI-generated paper-sculpture image, cut out; not a verified foldable model.'},
            'art_status': 'candidate', 'release_approved': False, 'variants': variants}
    (folder / 'meta.json').write_text(json.dumps(meta, indent=2, ensure_ascii=False) + '\n', encoding='utf-8')
    return check(folder)


def sheet(numbers, output, destination):
    # Preview approximates the renderer's two alpha shadows; Android uses BlurMaskFilter.
    result = Image.new('RGB', (900, len(numbers) * 520), '#F2EDE4')
    d = ImageDraw.Draw(result)
    for i, num in enumerate(numbers):
        for j, theme in enumerate(('light', 'dark')):
            bg = '#F2EDE4' if theme == 'light' else '#16130F'
            panel = Image.new('RGBA', (450, 520), bg)
            draw = ImageDraw.Draw(panel)
            draw.text((160, 20), f'No. {num:03} {theme} - candidate', fill='#2A2622' if not j else '#E8E1D4')
            clock_font = ImageFont.truetype(str(ROOT / 'app/src/main/res/font/fraunces_light.ttf'), 120)
            draw.text((135, 48), '09\n41', font=clock_font, fill='#2A2622' if not j else '#E8E1D4', spacing=-25)
            art = Image.open(output / f'{num:03}' / f'subject_{theme}.webp').convert('RGBA').resize((400, 400), Image.Resampling.LANCZOS)
            for blur, offset, opacity in ((10, 12, .26 if not j else .50), (2.4, 2, .14 if not j else .30)):
                alpha = art.getchannel('A').filter(ImageFilter.GaussianBlur(blur)).point(lambda x: round(x * opacity))
                layer = Image.new('RGBA', (400, 400), (0, 0, 0, 0)); layer.putalpha(alpha)
                panel.alpha_composite(layer, (25 + offset, 65 + offset))
            panel.alpha_composite(art, (25, 65))
            result.paste(panel.convert('RGB'), (j * 450, i * 520))
    destination.parent.mkdir(parents=True, exist_ok=True)
    result.save(destination)
    # Centered crop of the uppermost subject edge, enlarged 200%.
    art = Image.open(output / f'{numbers[0]:03}' / 'subject_light.webp').convert('RGBA')
    bbox = art.getchannel('A').getbbox()
    area = art.crop((max(0, (bbox[0]+bbox[2])//2-100), max(0, bbox[1]-50), min(1440, (bbox[0]+bbox[2])//2+100), min(1440, bbox[1]+150)))
    area.resize((area.width * 2, area.height * 2), Image.Resampling.NEAREST).save(destination.with_name(destination.stem + '-edge-200.png'))


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument('folds', nargs='+', type=int, choices=PILOT)
    parser.add_argument('--weights', type=Path, default=ROOT / 'build/birefnet/model.onnx')
    parser.add_argument('--output', type=Path, default=ROOT / 'content/production/folds/2028')
    parser.add_argument('--sheet', type=Path, default=ROOT / 'build/cutout-review/quick-sheet.png')
    args = parser.parse_args()
    if digest(args.weights) != WEIGHTS_SHA256:
        raise SystemExit('BiRefNet weights SHA-256 mismatch')
    import onnxruntime as ort
    options = ort.SessionOptions(); options.intra_op_num_threads = 1; options.inter_op_num_threads = 1
    session = ort.InferenceSession(str(args.weights), sess_options=options, providers=['CPUExecutionProvider'])
    failures = {num: run(num, session, args.output) for num in args.folds}
    sheet(args.folds, args.output, args.sheet)
    print(json.dumps(failures, indent=2))
    return int(any(failures.values()))


if __name__ == '__main__':
    sys.exit(main())
