<p align="center"><img src="docs/icon.png" width="96" height="96" alt=""></p>

# Hearth & Comfort

A Fabric mod for Minecraft that makes a cosy home worth building: decorate it to raise its comfort, then rest
by the fire or sleep to become **Rested**, gaining regeneration and a little speed for longer the cosier it is.
For players who want Valheim's comfort system in Minecraft.

[![CI](https://github.com/cjber/hearth-and-comfort/actions/workflows/ci.yml/badge.svg)](https://github.com/cjber/hearth-and-comfort/actions/workflows/ci.yml)

Download it from [Modrinth](https://modrinth.com/mod/hearth-and-comfort) or [GitHub Releases](https://github.com/cjber/hearth-and-comfort/releases).

![A decorated glass room with a campfire, the Comfort 10 readout beside the hotbar and the Rested icon](docs/screenshots/at-home-rested.png)

## How it works

| | |
|---|---|
| **Comfort** | One point for each distinct kind of decoration within 8 blocks: bed, lit fire, seating (stairs), table, carpet, banner, potted plant, books, lighting. One more for a roof overhead. |
| **At home** | Under a roof with a lit campfire or fire nearby. A "Comfort: N" readout appears beside the hotbar. |
| **Rested** | Stay at home for 20 seconds, or sleep through the night. Regeneration and 10% speed for 8 minutes plus 1 minute per comfort point. |

| Outside | Rested |
|---|---|
| ![The same room from outside: no readout](docs/screenshots/outside.png) | ![The inventory showing Rested with 17:55 left](docs/screenshots/rested-effect.png) |

Tune it in `config/hearthcomfort.json`. Data packs can add decoration kinds as `hearthcomfort:comfort/<name>` block tags.

## Install

Needs Minecraft 26.4 or 26.1.2 with [Fabric Loader](https://fabricmc.net/use/) and [Fabric API](https://modrinth.com/mod/fabric-api).
Put the jar for your Minecraft version in your `mods` folder.

## Build from source

```sh
./gradlew build                                # jar for 26.4 in build/libs
./gradlew -Pminecraft_version=26.1.2 build     # jar for 26.1.2
```

[Contributing](https://github.com/cjber/.github/blob/main/CONTRIBUTING.md) ·
[Security](https://github.com/cjber/.github/blob/main/SECURITY.md) · [MIT licence](LICENSE)
