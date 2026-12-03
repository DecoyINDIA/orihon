"""Propose shared Inline clock anchors from both candidate masks before a native sweep."""

import argparse
import json
from pathlib import Path

import numpy as np
from PIL import Image, ImageDraw, ImageFont


ROOT = Path(__file__).resolve().parents[2]
WIDTH, HEIGHT = 360, 800
SAMPLE_TIMES = ("09:11", "23:59", "00:00", "11:11", "12:34", "20:08")


def sample_glyphs():
    size = round(WIDTH * .21)
    font = ImageFont.truetype(ROOT / "app/src/main/res/font/fraunces_light.ttf", size)
    baseline = round(HEIGHT * .18) + font.getmetrics()[0]
    tracking = -.03 * size
    for time in SAMPLE_TIMES:
        advances = [font.getlength(char) for char in time]
        x = (WIDTH - sum(advances) - tracking * (len(time) - 1)) / 2
        glyphs = []
        for char, advance in zip(time, advances):
            if char != ":":
                mask = Image.new("L", (WIDTH, HEIGHT))
                ImageDraw.Draw(mask).text((x, baseline), char, anchor="ls", font=font, fill=255)
                left, top, right, bottom = mask.getbbox()
                pixels = np.asarray(mask.crop((left, top, right, bottom)), dtype=np.float32)
                glyphs.append((left, top, pixels, 255 * pixels.sum()))
            x += advance + tracking
        yield glyphs


def measure(mask, left, anchor_top, glyphs):
    worst = 0.0
    for x, y, glyph, area in glyphs:
        y -= anchor_top
        x -= left
        height, width = glyph.shape
        start_y, end_y = max(0, y), min(mask.shape[0], y + height)
        start_x, end_x = max(0, x), min(mask.shape[1], x + width)
        if start_y < end_y and start_x < end_x:
            covered = (mask[start_y:end_y, start_x:end_x]
                       * glyph[start_y - y:end_y - y, start_x - x:end_x - x]).sum() / area
            worst = max(worst, float(covered))
    return worst


def propose(folder, samples):
    meta = json.loads((folder / "meta.json").read_text(encoding="utf-8"))
    anchor = meta["anchor"]["clock"]
    side = round(WIDTH * anchor["scale"])
    left = round(WIDTH * anchor["x"] - side / 2)
    masks = []
    for variant in ("light", "dark"):
        with Image.open(folder / f"subject_{variant}.webp") as subject:
            alpha = subject.getchannel("A").resize((side, side), Image.Resampling.BILINEAR)
            masks.append(np.asarray(alpha, dtype=np.float32))
    for top in range(round(.36 * HEIGHT), round(.08 * HEIGHT) - 1, -2):
        coverage = [[measure(mask, left, top, glyphs) for glyphs in samples] for mask in masks]
        if all(max(theme) >= .025 and max(theme) <= .23 for theme in coverage):
            return round(top / HEIGHT, 6)
    return None


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("candidates", type=Path)
    parser.add_argument("--output", type=Path, required=True)
    parser.add_argument("--keep", type=Path, help="Keep the already verified overrides in this JSON map")
    args = parser.parse_args()
    anchors = json.loads(args.keep.read_text(encoding="utf-8")) if args.keep else {}
    samples = list(sample_glyphs())
    missing = []
    for meta in sorted(args.candidates.glob("[0-9][0-9][0-9]/meta.json")):
        fold = meta.parent.name
        if fold not in anchors:
            anchor = propose(meta.parent, samples)
            if anchor is None:
                missing.append(fold)
            else:
                anchors[fold] = anchor
    args.output.parent.mkdir(parents=True, exist_ok=True)
    args.output.write_text(json.dumps(anchors, indent=2, sort_keys=True) + "\n", encoding="utf-8")
    print(f"{len(anchors)} anchor overrides. No safe sampled placement for: {', '.join(missing) or 'none'}")


if __name__ == "__main__":
    main()
