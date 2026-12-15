# Hearth & Comfort

A Fabric mod for Minecraft that makes a cosy home worth building: decorate it to raise its comfort, then rest
by the fire or sleep to become **Rested**, gaining regeneration and a little speed for longer the cosier it is.
For players who want Valheim's comfort system in Minecraft.

[![CI](https://github.com/cjber/hearth-and-comfort/actions/workflows/ci.yml/badge.svg)](https://github.com/cjber/hearth-and-comfort/actions/workflows/ci.yml)

## How it works

| | |
|---|---|
| **Comfort** | One point for each distinct kind of decoration within 8 blocks: bed, lit fire, seating (stairs), table, carpet, banner, potted plant, books, lighting. One more for a roof overhead. |
| **At home** | Under a roof with a lit campfire or fire nearby. A "Comfort: N" readout appears beside the hotbar. |
| **Rested** | Stay at home for 20 seconds, or sleep through the night. Regeneration and 10% speed for 8 minutes plus 1 minute per comfort point. |

Tune it in `config/hearthcomfort.json`. Data packs can add decoration kinds as `hearthcomfort:comfort/<name>` block tags.

## Install

Needs Minecraft 26.4 with [Fabric Loader](https://fabricmc.net/use/) and [Fabric API](https://modrinth.com/mod/fabric-api).
Put the jar in your `mods` folder.

## Build from source

```sh
./gradlew build   # jar in build/libs
```

[Contributing](https://github.com/cjber/.github/blob/main/CONTRIBUTING.md) ·
[Security](https://github.com/cjber/.github/blob/main/SECURITY.md) · [MIT licence](LICENSE)
