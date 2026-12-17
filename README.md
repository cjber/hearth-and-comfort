<p align="center"><img src="docs/icon.png" width="96" height="96" alt=""></p>

# Hearth & Comfort

Decorate a roofed room and light a fire in it. The cosier the room, the longer you stay Rested, a
regeneration and speed buff. Stand by the fire for 20 seconds, or sleep through the night, to get it.
Type `/comfort` to see what counts and what is missing.

[![CI](https://github.com/cjber/hearth-and-comfort/actions/workflows/ci.yml/badge.svg)](https://github.com/cjber/hearth-and-comfort/actions/workflows/ci.yml)
[![Release](https://img.shields.io/github/v/release/cjber/hearth-and-comfort)](https://github.com/cjber/hearth-and-comfort/releases)

Download it from [Modrinth](https://modrinth.com/mod/hearth-and-comfort) or [GitHub Releases](https://github.com/cjber/hearth-and-comfort/releases).

![A furnished room with the Well Rested toast, the message You feel rested, the Rested timer and Comfort 12](docs/screenshots/well-rested-toast.png)

Resting beside a lit campfire at comfort 12: the Well Rested toast, the Rested timer and the comfort readout.

## How comfort works

Each kind of decoration within 8 blocks of you adds one point, and a roof overhead adds one more, up to
12. Two blocks of the same kind do not stack.

- Bed.
- Lit fire: a campfire, fire or soul fire. Unlit campfires, candles and redstone lamps count for nothing.
- Seating: any stairs.
- Table: crafting, cartography, fletching or smithing table, loom, stonecutter or grindstone.
- Carpet, banner and potted plant.
- Books: bookshelf, chiseled bookshelf, lectern or wooden shelf.
- Lighting: torch, lantern, candle, redstone lamp, glowstone, shroomlight or sea lantern.
- Window: glass, stained glass or a glass pane.
- Storage: chest, barrel, ender chest, shulker box or copper chest.

You are at home when you stand under a roof with a lit fire in range. Your comfort then shows beside the
hotbar. `/comfort` lists the kinds it found, the kinds still missing, and whether the roof and fire count.

## Rested

At home, a 20 second countdown shows beside the comfort readout. When it ends, or when you wake after
sleeping through the night, you become Rested: regeneration and 10% more speed for 8 minutes plus 1
minute per comfort point. The timer shows beside the hotbar while you are at home, and in the effect list. Sleeping uses the
comfort of the room around the bed. Rested does not start again while you still have it.

Four advancements mark the way: settle in at home, reach comfort 8, reach 12, and become Rested.

![A small spruce hut with a campfire and a bed, and the /comfort output in chat](docs/screenshots/comfort-bare.png)

A bare hut with a roof, a fire and a bed. /comfort lists what counts and what is missing.

![The furnished timber room with the /comfort output in chat](docs/screenshots/comfort-furnished.png)

The furnished room scores 12 of 12.

![The furnished room with the Comfort 12 readout and the resting countdown beside the hotbar](docs/screenshots/at-home-resting.png)

Comfort 12 and the resting countdown beside the hotbar.

![The same room with the Rested icon in the top right and the Rested timer beside the hotbar](docs/screenshots/at-home-rested.png)

Rested, with its timer beside the hotbar.

![The inventory showing Rested with its time left](docs/screenshots/rested-effect.png)

Rested in the inventory, with its time left.

![Sleeping in the red bed at night with the Leave Bed button and comfort 12](docs/screenshots/sleeping.png)

Sleeping in the red bed at night in the lit room.

![The same room from outside, with no readout beside the hotbar](docs/screenshots/outside.png)

Outside, the readout is hidden.

## Configure

The mod writes `config/hearthcomfort.json` on first start and works without changes. Edit it and restart
the game or server.

| Field | Default | Meaning |
|---|---|---|
| `comfortRadius` | 8 | Distance in blocks searched for decorations and fires. |
| `restSeconds` | 20 | Seconds spent at home before Rested starts. |
| `baseDurationSeconds` | 480 | Base Rested duration in seconds. |
| `secondsPerComfort` | 60 | Extra Rested seconds per comfort point. |
| `regenIntervalTicks` | 50 | Ticks between healing pulses. |
| `regenAmount` | 1.0 | Health points healed per pulse. |
| `speedBonus` | 0.10 | Movement speed bonus as a fraction. |
| `grantRestedOnSleep` | true | Whether sleeping through the night grants Rested. |

Data packs add kinds as block tags under `hearthcomfort:comfort/<name>` and change what counts as a fire in `hearthcomfort:heat_sources`.

## Install

Needs Minecraft 26.4 or 26.1.2, [Fabric Loader](https://fabricmc.net/use/) 0.20.1 or later, Fabric API and Java 25 or newer. Put
the jar for your Minecraft version in `mods`. Install it on the server and on every client: the server
tracks comfort, the client draws the readout. No other mods are required.

## Build from source

```sh
./gradlew build runGametest                              # Minecraft 26.4: jar in build/libs, unit and server gametests
./gradlew -Pminecraft_version=26.1.2 build runGametest   # Minecraft 26.1.2
scripts/capture.sh                                       # remake docs/screenshots on Xvfb
```

[Contributing](https://github.com/cjber/.github/blob/main/CONTRIBUTING.md) ·
[Security](https://github.com/cjber/.github/blob/main/SECURITY.md) · [MIT licence](LICENSE)
