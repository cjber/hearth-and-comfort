#!/usr/bin/env bash
# Rebuild docs/screenshots by running the client gametest on its own Xvfb display.
set -euo pipefail
cd "$(dirname "$0")/.."

# Muted (MOD-11b): the repo-local profile starts with the master volume at zero.
mkdir -p build/run/clientGameTest
grep -q soundCategory_master build/run/clientGameTest/options.txt 2>/dev/null ||
  echo "soundCategory_master:0.0" >> build/run/clientGameTest/options.txt

# Other sessions share this machine's X display numbers, so a start can lose the race: retry.
for attempt in 1 2 3; do
  env -u WAYLAND_DISPLAY XDG_SESSION_TYPE=x11 SDL_VIDEODRIVER=x11 LIBGL_ALWAYS_SOFTWARE=1 \
    ALSOFT_DRIVERS=null SDL_AUDIODRIVER=dummy \
    xvfb-run -n "$((300 + RANDOM % 600))" -s "-screen 0 1920x1080x24" ./gradlew --no-daemon runClientGameTest && break
  [ "$attempt" = 3 ] && exit 1
done

shots=build/run/clientGameTest/screenshots
mkdir -p docs/screenshots
cp "$shots/hearthcomfort-10-fire-a.png" docs/screenshots/hearth-fireplace.png
cp "$shots/hearthcomfort-9-logs.png" docs/screenshots/hearth-logs.png
cp "$shots/hearthcomfort-12-mug.png" docs/screenshots/cocoa-mug.png
cp "$shots/hearthcomfort-3-toast.png" docs/screenshots/well-rested-toast.png
cp "$shots/hearthcomfort-5-inventory.png" docs/screenshots/rested-effect.png
cp "$shots/hearthcomfort-6-sleeping.png" docs/screenshots/sleeping.png
cp "$shots/hearthcomfort-7-bare.png" docs/screenshots/comfort-bare.png
cp "$shots/hearthcomfort-8-furnished.png" docs/screenshots/comfort-furnished.png

python3 - <<'PY'
from pathlib import Path
from PIL import Image, ImageStat
import sys

expected = [
    "hearth-fireplace.png",
    "hearth-logs.png",
    "cocoa-mug.png",
    "well-rested-toast.png",
    "rested-effect.png",
    "sleeping.png",
    "comfort-bare.png",
    "comfort-furnished.png",
]
failed = False
for name in expected:
    path = Path("docs/screenshots") / name
    if not path.is_file():
        print(f"Missing capture: {path}", file=sys.stderr)
        failed = True
        continue
    image = Image.open(path).convert("RGB")
    mean = sum(ImageStat.Stat(image).mean) / 3
    spread = max(ImageStat.Stat(image).stddev)
    print(f"{name}: {image.width}x{image.height}, mean brightness {mean:.1f}, spread {spread:.1f}")
    if image.width < 1600 or image.height < 900:
        print(f"Rejected {name}: expected at least 1600x900, got {image.size}", file=sys.stderr)
        failed = True
    if mean < 40 or spread < 20:
        print(f"Rejected {name}: dark or blank capture", file=sys.stderr)
        failed = True
extra = sorted(p.name for p in Path("docs/screenshots").glob("*.png") if p.name not in expected)
if extra:
    print(f"Unreferenced screenshots present: {', '.join(extra)}", file=sys.stderr)
    failed = True
sys.exit(1 if failed else 0)
PY
