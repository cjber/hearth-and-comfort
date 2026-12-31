# Changelog

All notable changes to this project are documented here, in [Keep a Changelog](https://keepachangelog.com/en/1.1.0/) form.

## [Unreleased]

## [1.2.0] - 2026-12-31

### Added

- Build a Hearth and earn Rested on NeoForge 1.21.1 and Forge 1.20.1.
- The Fabric 26.4 file is listed and tested for Minecraft 26.4.1 too.

## [1.1.0] - 2026-12-25

### Added

- The Hearth: a stone fireplace with its own art. It holds up to four logs, is lit with flint and steel or a fire charge, and burns one log every five minutes. While lit it counts as a fire and as a new comfort kind, so full comfort is now 13. Craft it from 8 stone bricks around a campfire.
- The Mug of Cocoa: 2 cocoa beans, sugar and a milk bucket make two. Drunk at home it gives Rested at once, or adds three minutes to the Rested you have.
- `hearthLogSeconds` and `mugBonusSeconds` options in `config/hearthcomfort.json`.

### Changed

- Full comfort is 13 and "Fully Furnished" asks for it.
- New mod icon: the lit Hearth sprite on a plain dusk-blue background.

### Fixed

- A campfire now teaches the Hearth recipe and cocoa beans teach the Mug of Cocoa when limited crafting is on.
- A lit Hearth holding zero logs now has a model facing all four directions.
- `/comfort` and Well Rested explain how to rest even when sleep rewards are disabled.
- The HUD Rested timer now matches the inventory timer format.
- Holding anything but a log or a lighter, you can now use it on the Hearth as usual: place decorations against it and drink cocoa beside it.
- The Hearth & Comfort advancement tab no longer shows its first entry as never earned.

## [1.0.0] - 2026-12-17

### Added

- Windows (glass, glass panes and stained glass) and storage (chests, barrels, copper chests and shulker boxes) now count as decoration kinds, raising the maximum comfort to 12. Torches, more work tables and wooden shelves count for their kinds.
- The HUD shows a resting countdown beside the Comfort readout and a Rested timer while the effect is active.
- Four advancements under a Hearth & Comfort tab: "Home, Warm Home" (stand under a roof beside a lit fire), "Cosy" (reach comfort 8), "Fully Furnished" (reach comfort 12 with every kind of decoration) and "Well Rested" (rest at home or sleep through the night).
- `regenAmount` and `grantRestedOnSleep` options in `config/hearthcomfort.json`.
- A `/comfort` command that shows your comfort out of the maximum, whether the roof and a lit fire count, which kinds of decoration are counted and which are still missing.
- A build for Minecraft 26.1.2, beside the 26.4 one.
- A message and sound when Rested is granted.

### Changed

- New mod icon: a hand-drawn pixel-art campfire, replacing the generated fireplace image.
- Resting now only counts down while you are not already Rested, and sleeping uses the comfort score at the bed.

## [0.1.0] - 2026-12-15

### Added

- Comfort: nearby decoration raises your home's comfort, one point per distinct kind (bed, fire, seating, table, carpet, banner, plants, books, lighting) plus one for a roof overhead. Data packs can add kinds as `hearthcomfort:comfort/*` block tags.
- Rested: rest 20 seconds at home (sheltered, near a lit fire) or sleep through the night to gain regeneration and 10% speed for 8 minutes plus 1 minute per comfort point.
- A "Comfort: N" readout beside the hotbar while you are at home.
- `config/hearthcomfort.json` for radius, timings and buff strength.
- A mod icon, a stone fireplace with a sleeping cat, in the mod list and the README.
