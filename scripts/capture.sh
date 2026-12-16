#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."

xvfb-run -a -s "-screen 0 1280x720x24" ./gradlew --no-daemon runClientGameTest

shots=build/run/clientGameTest/screenshots
cp "$shots/hearthcomfort-1-outside.png" docs/screenshots/outside.png
cp "$shots/hearthcomfort-2-resting.png" docs/screenshots/at-home-resting.png
cp "$shots/hearthcomfort-3-rested.png" docs/screenshots/at-home-rested.png
cp "$shots/hearthcomfort-4-inventory.png" docs/screenshots/rested-effect.png
