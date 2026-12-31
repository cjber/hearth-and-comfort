<p align="center"><img src="media/icon-400.png" width="96" height="96" alt=""></p>

# Hearth & Comfort

Decorate a roofed room, build a Hearth and light it. The cosier the room, the longer you stay Rested, a
regeneration and speed buff. Stand by the fire for 20 seconds, drink a Mug of Cocoa or sleep through the night to get it.
Type `/comfort` to see what counts and what is missing.

[![CI](https://github.com/cjber/hearth-and-comfort/actions/workflows/ci.yml/badge.svg)](https://github.com/cjber/hearth-and-comfort/actions/workflows/ci.yml)
[![Release](https://img.shields.io/github/v/release/cjber/hearth-and-comfort)](https://github.com/cjber/hearth-and-comfort/releases)

Download it from [CurseForge](https://www.curseforge.com/minecraft/mc-mods/hearth-comfort) or [GitHub Releases](https://github.com/cjber/hearth-and-comfort/releases).

![A furnished room with a lit Hearth, a bed, bookshelves and lanterns](docs/screenshots/comfort-furnished.png)

## Comfort

Each kind of decoration within 8 blocks of you adds one point, and a roof overhead adds one more, up to
13. Two blocks of the same kind do not stack.

- Bed.
- Lit fire: a campfire, fire, soul fire or a lit Hearth. Unlit campfires, candles and redstone lamps count for nothing.
- Hearth: a lit Hearth is also a kind of its own.
- Seating: any stairs.
- Table: crafting, cartography, fletching or smithing table, loom, stonecutter or grindstone.
- Carpet, banner and potted plant.
- Books: bookshelf, chiseled bookshelf, lectern or wooden shelf.
- Lighting: torch, lantern, candle, redstone lamp, glowstone, shroomlight or sea lantern.
- Window: glass, stained glass or a glass pane.
- Storage: chest, barrel, ender chest, shulker box or copper chest.

You are at home when you stand under a roof with a lit fire in range. Your comfort then shows beside the
hotbar. `/comfort` lists the kinds it found, the kinds still missing, and whether the roof and fire count.

![A bare spruce hut with a campfire and a bed, and the /comfort output in chat](docs/screenshots/comfort-bare.png)

A bare hut with a roof, a fire and a bed. /comfort lists what counts and what is missing.

## The Hearth

A stone fireplace with its own look. Craft it from 8 stone bricks around a campfire, set it down, and
right-click it with logs: it holds up to four. Light it with flint and steel or a fire charge and it
burns one log every five minutes, then goes out. Right-click it with an empty hand to see how many logs
are left. Break it with a pickaxe to take it with you.

![The Hearth lit in the furnished room, with its flame glowing in the stone](docs/screenshots/hearth-fireplace.png)

A lit Hearth counts as a fire and as a kind of its own, which is what takes full comfort from 12 to 13.

![The furnished room with the /comfort output in chat showing 13 of 13](docs/screenshots/comfort-furnished.png)

The furnished room scores 13 of 13.

## Mug of cocoa

Craft 2 cocoa beans, sugar and a milk bucket for two mugs. Drink one at home and you become Rested at once.
If you are already Rested, it adds three minutes. Away from home it is plain food.

![Drinking a Mug of Cocoa beside the Hearth](docs/screenshots/cocoa-mug.png)

A mug of cocoa by the fire.

## Rested

At home, a 20 second countdown shows beside the comfort readout. When it ends, when you drink cocoa, or
when you wake after sleeping through the night, you become Rested: regeneration and 10% more speed for 8
minutes plus 1 minute per comfort point. The timer shows beside the hotbar while you are at home, and in
the effect list. Sleeping uses the comfort of the room around the bed. Rested does not start again while you
still have it.

Four advancements under a Hearth & Comfort tab mark the way: "Home, Warm Home", "Cosy" (comfort 8), "Fully Furnished" (comfort 13) and "Well Rested".

![A furnished room with the Well Rested toast, the message You feel rested, the Rested timer and the comfort readout](docs/screenshots/well-rested-toast.png)

The Well Rested toast, the Rested timer and the comfort readout.

![The inventory showing Rested with its time left](docs/screenshots/rested-effect.png)

Rested in the inventory, with its time left.

![Sleeping in the red bed at night with the Leave Bed button](docs/screenshots/sleeping.png)

Sleeping in the red bed at night in the lit room.

## Configure

The mod writes `config/hearthcomfort.json` on first start and works without changes. Restart the game
or server after editing.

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
| `hearthLogSeconds` | 300 | Seconds one log burns in a Hearth. |
| `mugBonusSeconds` | 180 | Rested seconds a Mug of Cocoa adds when you already have it. |

Data packs add kinds as block tags under `hearthcomfort:comfort/<name>` and change what counts as a fire in `hearthcomfort:heat_sources`.

## Compatibility

Install the matching file on the server and on every client. The server tracks comfort and the client draws the readout.

- Minecraft 26.4.1, 26.4 and 26.1.2 use [Fabric Loader](https://fabricmc.net/use/) 0.20.1 or later, Fabric API and Java 25.
- Minecraft 1.21.1 uses NeoForge and Java 21.
- Minecraft 1.20.1 uses Forge and Java 17.

## Build from source

Run Gradle with JDK 25. The Forge and NeoForge test runs also need JDK 21.

```sh
./gradlew build runGametest                              # Minecraft 26.4: jar in build/libs, unit and server gametests
./gradlew -Pminecraft_version=26.1.2 build runGametest   # Minecraft 26.1.2
./gradlew --no-configuration-cache -Pminecraft_version=1.21.1 -Ploom.platform=neoforge build runGametest
./gradlew --no-configuration-cache -Pminecraft_version=1.20.1 -Ploom.platform=forge build runGametest
scripts/capture.sh                                       # remake docs/screenshots on Xvfb
```

The source is on [GitHub](https://github.com/cjber/hearth-and-comfort), and the mod was requested on
[peon.gg](https://peon.gg/requests/20). It was written with help from AI coding agents.

## Support

Free, with nothing locked behind it. If it saves you time, you can [sponsor me on GitHub](https://github.com/sponsors/cjber), which takes no fees, or [buy me a coffee on Ko-fi](https://ko-fi.com/cjber). For help or bug reports, [join me on Discord](https://discord.gg/FpHugGxRJY) or [open an issue](https://github.com/cjber/hearth-and-comfort/issues).

[![Join me on Discord](https://raw.githubusercontent.com/cjber/forever-core/main/docs/discord-button.png)](https://discord.gg/FpHugGxRJY) [![Sponsor me on GitHub](https://raw.githubusercontent.com/cjber/forever-core/main/docs/github-sponsors-button.png)](https://github.com/sponsors/cjber) [![Support me on Ko-fi](https://raw.githubusercontent.com/cjber/forever-core/main/docs/kofi-button.png)](https://ko-fi.com/cjber)

Made by Cillian Berragan · [cillian.dev](https://cillian.dev/) · [GitHub](https://github.com/cjber)

[Contributing](https://github.com/cjber/.github/blob/main/CONTRIBUTING.md) ·
[Security](https://github.com/cjber/.github/blob/main/SECURITY.md) · [MIT licence](LICENSE)
