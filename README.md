<p align="center"><img src="docs/icon.png" width="96" height="96" alt=""></p>

# Hearth & Comfort

A Fabric mod for Minecraft 26.4 that makes a cosy home worth building. Decorate a roofed room to raise
its comfort, then rest by the fire or sleep through the night to become Rested, with regeneration and a
little speed for longer the cosier it is. For players who want Valheim's comfort system in Minecraft.

[![CI](https://github.com/cjber/hearth-and-comfort/actions/workflows/ci.yml/badge.svg)](https://github.com/cjber/hearth-and-comfort/actions/workflows/ci.yml)
[![Release](https://img.shields.io/github/v/release/cjber/hearth-and-comfort)](https://github.com/cjber/hearth-and-comfort/releases)

![A cosy room with the Well Rested advancement toast, the message You feel rested, the Rested timer and Comfort 12](docs/screenshots/well-rested-toast.png)

Resting at home beside a lit campfire: the Well Rested advancement toast, the message You feel rested,
the Rested timer and comfort 12.

## How it works

| | |
|---|---|
| **Comfort** | One point for each distinct kind of decoration within 8 blocks: bed, lit fire, seating (stairs), table, carpet, banner, potted plant, books and shelves, lighting, windows, and storage. One more point for a roof overhead, up to 12. |
| **At home** | Under a roof with a lit campfire or fire nearby. A "Comfort: N" readout appears beside the hotbar, with a resting countdown until Rested starts. |
| **Rested** | Stay at home for 20 seconds while not already Rested, or sleep through the night. Regeneration and 10% speed for 8 minutes plus 1 minute per comfort point, shown as a timer beside the hotbar and in the effect list. |

![A timber room with windows and storage, the Comfort 12 readout and the resting countdown](docs/screenshots/at-home-resting.png)

A timber room with windows, a bed, storage, a table and a lit campfire: comfort 12, and the resting
countdown beside the hotbar.

![The same room with the Rested icon in the top right and the Rested timer beside the hotbar](docs/screenshots/at-home-rested.png)

The same room with the Rested icon in the top right and the Rested timer and comfort 12 beside the
hotbar.

![The same room from outside, with no readout beside the hotbar](docs/screenshots/outside.png)

The same room from outside. The readout only appears when you are sheltered and near a lit fire.

![The inventory showing Rested with its time left](docs/screenshots/rested-effect.png)

Rested in the inventory, with its time left.

![Sleeping in the red bed at night in the lit room, with Leave Bed and comfort 12](docs/screenshots/sleeping.png)

Sleeping in the red bed at night in the lit room, with the Leave Bed button and comfort 12 beside the
hotbar.

Four advancements mark the way: settle in at home, reach comfort 8 and 12, and become Rested.

## Configure

The mod works without a config file. On first start it writes `config/hearthcomfort.json` with these
defaults. Edit the file and restart the game or server to apply changes.

| Field | Default | Meaning |
|---|---|---|
| `comfortRadius` | 8 | Distance in blocks searched for decorations and heat sources. |
| `restSeconds` | 20 | Seconds spent at home before Rested starts. |
| `baseDurationSeconds` | 480 | Base Rested duration in seconds. |
| `secondsPerComfort` | 60 | Extra Rested seconds per comfort point. |
| `regenIntervalTicks` | 50 | Ticks between healing pulses from Rested. |
| `regenAmount` | 1.0 | Health points healed per pulse. |
| `speedBonus` | 0.10 | Movement speed bonus as a fraction. |
| `grantRestedOnSleep` | true | Whether sleeping through the night grants Rested. |

Data packs can add new decoration kinds as block tags under `hearthcomfort:comfort/<name>`, and change
the blocks that count as heat sources in `hearthcomfort:heat_sources`.

## Install

Needs Minecraft 26.4 with [Fabric Loader](https://fabricmc.net/use/), [Fabric API](https://modrinth.com/mod/fabric-api)
and Java 25. Put the jar in your `mods` folder.

## Compatibility

Install the mod on both the server and every client. The server tracks comfort and Rested, and the
client draws the HUD. In singleplayer both sides run in the same game. No other mods are required.

## Build from source

```sh
./gradlew build runGametest      # jar in build/libs, unit tests and server gametests
scripts/capture.sh               # remake docs/screenshots on Xvfb
```

[Contributing](https://github.com/cjber/.github/blob/main/CONTRIBUTING.md) ·
[Security](https://github.com/cjber/.github/blob/main/SECURITY.md) · [MIT licence](LICENSE)
