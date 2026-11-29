#!/usr/bin/env python3
"""Assemble the frames written by ScreenshotTest#demoFlow_english into docs/demo.gif.

Usage:
    ./gradlew :app:testDebugUnitTest --tests '*ScreenshotTest*' -PrecordScreenshots
    python3 scripts/make_demo_gif.py
"""
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent
FRAMES = sorted((ROOT / "app/build/demo-frames").glob("frame_*.png"))
OUTPUT = ROOT / "docs/demo.gif"
WIDTH = 360  # README-friendly size; keeps the GIF small


def main() -> None:
    if not FRAMES:
        raise SystemExit("No frames found. Run the screenshot tests with -PrecordScreenshots first.")
    images = []
    for path in FRAMES:
        image = Image.open(path).convert("RGB")
        height = round(image.height * WIDTH / image.width)
        images.append(image.resize((WIDTH, height), Image.LANCZOS))
    durations = [1400] * len(images)
    durations[0] = 1800
    durations[-1] = 3000
    images[0].save(OUTPUT, save_all=True, append_images=images[1:], duration=durations,
                   loop=0, optimize=True)
    print(f"Wrote {OUTPUT.relative_to(ROOT)} ({len(images)} frames, {OUTPUT.stat().st_size // 1024} KB)")


if __name__ == "__main__":
    main()
